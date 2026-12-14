package com.business.inventory;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.*;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties="server.address=127.0.0.1")
class WorkflowTests extends TestDatabase {
    @Autowired WebApplicationContext context;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate db;
    MockMvc mvc;
    @BeforeEach void setup(){mvc=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();}
    RequestBuilder request(String path,String body,UUID key){
        var method=path.matches(".*/(approve|reject|start|status)")||path.matches("/production/\\d+/cancel")?patch("/api"+path):post("/api"+path);
        return method.with(user("owner").roles("ADMIN")).with(csrf()).contentType("application/json")
            .content("{\"requestId\":\""+key+"\""+(body.isEmpty()?"":","+body.replace("'","\""))+"}");
    }
    long write(String path,String body,int expected,UUID key)throws Exception{
        var response=mvc.perform(request(path,body,key)).andReturn().getResponse();
        assertEquals(expected,response.getStatus(),path+" "+response.getContentAsString());
        return json.readTree(response.getContentAsString()).path("id").asLong();
    }
    long write(String path,String body,int expected)throws Exception{return write(path,body,expected,UUID.randomUUID());}
    long product()throws Exception{
        String sku=UUID.randomUUID().toString();
        long category=write("/categories","'name':'"+sku+"'",201);
        String fields="'sku':'"+sku+"','name':'Box','categoryId':"+category+",'unit':'pcs','sellingPrice':10,'minimumStock':2";
        long id=write("/products",fields,201);
        write("/products",fields.replace(sku,sku.toUpperCase(Locale.ROOT)),409);
        stock(id,0);
        return id;
    }
    long draft(long product,int qty)throws Exception{
        return write("/sales","'items':[{'productId':"+product+",'quantity':"+qty+"}]",201);
    }
    void stock(long p,int qty){
        assertEquals(qty,db.queryForObject("select available_quantity from inventory where product_id=?",Integer.class,p));
        assertEquals(qty,db.queryForObject("select coalesce(sum(stock_after-stock_before),0) from stock_movements where product_id=?",Integer.class,p));
    }
    String form(String path,String... fields)throws Exception{
        var post=post(path).with(user("owner").roles("ADMIN")).with(csrf()).param("requestId",UUID.randomUUID().toString());
        for(int i=0;i<fields.length;i+=2)post.param(fields[i],fields[i+1]);
        return mvc.perform(post).andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
    }
    @Test void manufacturingAndSaleForms()throws Exception{
        long p=product(),q=product();
        String batch=form("/production","productId",""+p,"plannedQuantity","10","start","true","scheduledDate","2026-01-01");
        page(batch);
        form(batch+"/entries","acceptedQuantity","9","rejectedQuantity","1");
        stock(p,9);
        form("/inventory/opening-stock","productId",""+q,"quantity","4","reason","Opening");
        String draft=form("/sales","lineProduct",""+q,"lineProduct",""+p,"lineQuantity","2","lineQuantity","3","discount","1.75");
        page(draft);
        form(draft+"/confirm");
        stock(p,6);
        stock(q,2);
        form(draft+"/payments","method","CASH","kind","RECEIPT","amount","48.25");
        page(draft+"/receipt");
        assertEquals("PAID",db.queryForObject("select payment_status from sales where id=?",String.class,Long.valueOf(draft.substring(7))));
        page("/dashboard");
    }
    @Test void sequence()throws Exception{
        long p=product();
        long batch=write("/production","'productId':"+p+",'plannedQuantity':100",201);
        String output="/production/"+batch+"/entries";
        write(output,"'acceptedQuantity':1",409);
        write("/production/"+batch+"/start","",200);
        write(output,"'acceptedQuantity':60",200);stock(p,60);
        write(output,"'rejectedQuantity':5",200);stock(p,60);
        assertEquals(35,db.queryForObject("select planned_quantity-completed_quantity-rejected_quantity from production_batches where id=?",Integer.class,batch));
        write(output,"'acceptedQuantity':36",409);
        UUID key=UUID.randomUUID();
        write(output,"'acceptedQuantity':35",200,key);write(output,"'acceptedQuantity':35",200,key);
        write(output,"'acceptedQuantity':34",409,key);stock(p,95);
        long sale=draft(p,40);
        write("/sales/"+sale+"/confirm","",200);stock(p,55);
        write("/sales/"+draft(p,60)+"/confirm","",409);stock(p,55);
        long line=db.queryForObject("select id from sale_items where sale_id=?",Long.class,sale);
        String body="'saleId':"+sale+",'saleItemId':"+line+",'reason':'size','condition':'RESELLABLE','quantity':";
        long ret=write("/returns",body+"5",201);
        write("/returns/"+ret+"/approve","",200);stock(p,60);
        write("/returns/"+ret+"/approve","",409);
        write("/returns",body+"36",409);
        write("/damages","'productId':"+p+",'quantity':10,'reason':'broken'",201);stock(p,50);
        write("/sales/"+draft(p,50)+"/confirm","",200);stock(p,0);
        assertEquals("OUT_OF_STOCK",db.queryForObject("select status from products_on_hand where id=?",String.class,p));
        for(String page:List.of("/production/"+batch,"/inventory/"+p,"/products/"+p+"/edit","/sales/"+sale,"/sales/"+sale+"/receipt","/returns"))
            page(page);
    }
    void page(String url)throws Exception{
        var response=mvc.perform(get(url).with(user("owner").roles("ADMIN"))).andReturn().getResponse();
        assertEquals(200,response.getStatus(),url);
    }
    @org.springframework.beans.factory.annotation.Value("${local.server.port}") int port;
    @Test void httpSession()throws Exception{
        String root="http://127.0.0.1:"+port;
        try(var browser=java.net.http.HttpClient.newBuilder().cookieHandler(new java.net.CookieManager(null,java.net.CookiePolicy.ACCEPT_ALL)).build()){
            var body=java.net.http.HttpResponse.BodyHandlers.ofString();
            var token=java.net.http.HttpRequest.newBuilder(java.net.URI.create(root+"/api/csrf")).build();
            String csrf=json.readTree(browser.send(token,body).body()).path("token").asText();
            assertFalse(csrf.isEmpty());
            var login=java.net.http.HttpRequest.newBuilder(java.net.URI.create(root+"/login"))
                .header("Content-Type","application/x-www-form-urlencoded").header("X-CSRF-TOKEN",csrf)
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString("username=owner&password="+password)).build();
            var signed=browser.send(login,body);
            assertEquals(302,signed.statusCode());
            assertTrue(signed.headers().firstValue("location").orElseThrow().endsWith("/dashboard"));
            String fresh=json.readTree(browser.send(token,body).body()).path("token").asText();
            var create=java.net.http.HttpRequest.newBuilder(java.net.URI.create(root+"/categories"))
                .header("Content-Type","application/x-www-form-urlencoded").header("X-CSRF-TOKEN",fresh)
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString("name=HTTP&active=true&requestId="+UUID.randomUUID())).build();
            assertEquals(302,browser.send(create,body).statusCode());
            var list=browser.send(java.net.http.HttpRequest.newBuilder(java.net.URI.create(root+"/categories")).build(),body);
            assertEquals(200,list.statusCode());
            assertTrue(list.body().contains("HTTP"));
            assertTrue(list.body().contains("_csrf"));
        }
    }
    @Test void validationAndHistoricalPrices()throws Exception{
        long p=product();
        String fields="'productId':"+p+",'reason':'count','quantity':";
        for(String qty:List.of("-1","1.2","0"))write("/inventory/opening-stock",fields+qty,400);
        write("/inventory/opening-stock",fields+"5",200);
        long sale=draft(p,2);
        db.update("update products set selling_price=12 where id=?",p);
        write("/sales/"+sale+"/confirm","",409);
        stock(p,5);
        long next=draft(p,2);
        write("/sales/"+next+"/confirm","",200);
        db.update("update products set selling_price=15 where id=?",p);
        assertEquals(12,db.queryForObject("select unit_price from sale_items where sale_id=?",Integer.class,next));
        for(String url:List.of("/api/products/"+p,"/api/inventory/"+p,"/api/dashboard","/api/sales/"+next)){
            String body=mvc.perform(get(url).with(user("staff").roles("EMPLOYEE"))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            for(String hidden:List.of("unit_cost","manufacturing_cost","finance","estimated_profit"))assertFalse(body.contains(hidden));
        }
        var list=mvc.perform(get("/api/products?size=1").with(user("owner").roles("ADMIN"))).andReturn().getResponse();
        assertEquals(1,json.readTree(list.getContentAsString()).path("rows").size());
    }
    @Test void pages()throws Exception{
        for(String url:List.of("/login","/dashboard","/reports?period=week","/dashboard?period=year","/categories","/products","/products/add","/production","/production/create",
          "/inventory","/inventory/adjustments","/inventory/movements","/sales","/sales/create","/customers","/expenses","/damages",
          "/users","/audit","/settings","/reports","/account/password","/webjars/chart.js/4.4.7/dist/chart.umd.js",
          "/webjars/bootstrap/5.3.3/css/bootstrap.min.css","/css/app.css","/js/app.js"))page(url);
    }
    @Test void concurrentLastUnitAndRollback()throws Exception{
        long p=product(),other=product();
        String opening="'productId':"+p+",'quantity':1,'reason':'opening'";
        write("/inventory/opening-stock",opening,200);
        write("/inventory/opening-stock",opening,409);
        long multi=write("/sales","'items':[{'productId':"+p+",'quantity':1},{'productId':"+other+",'quantity':1}]",201);
        write("/sales/"+multi+"/confirm","",409);stock(p,1);
        assertEquals("DRAFT",db.queryForObject("select sale_status from sales where id=?",String.class,multi));
        long a=draft(p,1),b=draft(p,1);
        var gate=new CyclicBarrier(2);
        try(var pool=Executors.newFixedThreadPool(2)){
            var results=new ArrayList<Future<Integer>>();
            for(long sale:List.of(a,b))results.add(pool.submit(()->{
                gate.await();return mvc.perform(request("/sales/"+sale+"/confirm","",UUID.randomUUID())).andReturn().getResponse().getStatus();
            }));
            assertEquals(Set.of(200,409),Set.of(results.get(0).get(),results.get(1).get()));
        }
        stock(p,0);
        assertEquals(1,db.queryForObject("select count(*) from stock_movements where product_id=? and movement_type='SALE_OUT'",Integer.class,p));
    }
    @Test void monthlyReport()throws Exception{
        long p=product();
        write("/inventory/opening-stock","'productId':"+p+",'quantity':10,'reason':'opening'",200);
        long sale=draft(p,4);
        write("/sales/"+sale+"/confirm","",200);
        long line=db.queryForObject("select id from sale_items where sale_id=?",Long.class,sale);
        long ret=write("/returns","'saleId':"+sale+",'saleItemId':"+line+",'quantity':1,'condition':'RESELLABLE','reason':'size'",201);
        write("/returns/"+ret+"/approve","",200);
        long cancelled=draft(p,2);
        write("/sales/"+cancelled+"/confirm","",200);
        write("/sales/"+cancelled+"/cancel","'reason':'error'",200);
        db.update("update sales set sale_date='2020-01-31T18:30:00Z' where id=?",sale);
        db.update("update sales set sale_date='2020-01-31T18:29:59Z',cancelled_at='2020-02-04T00:00:00Z' where id=?",cancelled);
        db.update("update product_returns set approved_at='2020-02-29T18:29:59Z' where id=?",ret);
        var response=mvc.perform(get("/api/reports/sales?from=2020-02-01&to=2020-02-29").with(user("owner").roles("ADMIN")))
            .andExpect(status().isOk()).andReturn().getResponse();
        var result=json.readTree(response.getContentAsString());
        assertEquals(4,result.at("/flow/gross_sold").asInt());
        assertEquals(1,result.at("/flow/net_sold").asInt());
        assertEquals(10,result.at("/finance/net_revenue").asInt());
        assertTrue(result.at("/finance/estimated_profit").asText().startsWith("Unknown"));
        stock(p,7);
    }
    @Test void backupRestore()throws Exception{
        long product=product();
        write("/inventory/opening-stock","'productId':"+product+",'quantity':26,'reason':'drill'",200);
        try(var restored=java.sql.DriverManager.getConnection(restoreDrill(),"tester",password);
                var stmt=restored.prepareStatement("select available_quantity from inventory where product_id=?")){
            stmt.setLong(1,product);
            try(var rows=stmt.executeQuery()){
                assertTrue(rows.next());
                assertEquals(26,rows.getInt(1));
            }
        }
    }
    @Test void security()throws Exception{
        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/products").with(user("owner").roles("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(post("/login").with(csrf()).param("username","owner").param("password",password)).andExpect(redirectedUrl("/dashboard"));
        mvc.perform(post("/login").with(csrf()).param("username","owner").param("password",UUID.randomUUID().toString())).andExpect(redirectedUrl("/login?error"));
        for(String path:List.of("/users","/expenses","/api/reports/profit","/inventory/adjustments"))
            mvc.perform(get(path).with(user("employee").roles("EMPLOYEE"))).andExpect(status().isForbidden());
        String content=mvc.perform(get("/api/dashboard").with(user("employee").roles("EMPLOYEE"))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertFalse(content.contains("finance"));
    }
    @Test void customerPaymentsAndDamagedReturn()throws Exception{
        long customer=write("/customers","'name':'Customer'",201);
        long p=product();
        write("/inventory/opening-stock","'productId':"+p+",'quantity':3,'reason':'opening'",200);
        long sale=write("/sales","'customerId':"+customer+",'items':[{'productId':"+p+",'quantity':3}],'discount':1",201);
        String path="/sales/"+sale;
        write(path+"/confirm","",200);stock(p,0);
        write(path+"/confirm","",409);
        write(path+"/payments","'method':'CASH','amount':30",409);
        write(path+"/payments","'method':'UPI','amount':29",200);
        write(path+"/cancel","'reason':'paid'",409);
        long line=db.queryForObject("select id from sale_items where sale_id=?",Long.class,sale);
        for(int n:List.of(1,2)){
            long r=write("/returns","'saleId':"+sale+",'saleItemId':"+line+",'reason':'broken','condition':'DAMAGED','quantity':"+n,201);
            write("/returns/"+r+"/approve","",200);stock(p,0);
        }
        write(path+"/payments","'method':'CASH','kind':'REFUND','amount':30",409);
        write(path+"/payments","'method':'CASH','kind':'REFUND','amount':29",200);
        assertEquals("REFUNDED",db.queryForObject("select payment_status from sales where id=?",String.class,sale));
        assertEquals(0,db.queryForObject("select count(*) from stock_movements where product_id=? and movement_type='DAMAGE_OUT'",Integer.class,p));
    }
    @Test void concurrentReplayAndCancel()throws Exception{
        long p=product();
        long batch=write("/production","'start':true,'productId':"+p+",'plannedQuantity':8",201);
        String output="/production/"+batch+"/entries";
        write(output,"'rejectedQuantity':1",200);
        UUID key=UUID.randomUUID();
        var gate=new CyclicBarrier(2);
        Callable<Long> send=()->{gate.await();return write(output,"'acceptedQuantity':2",200,key);};
        try(var pool=Executors.newFixedThreadPool(2)){
            var first=pool.submit(send);var second=pool.submit(send);
            assertEquals(batch,first.get());assertEquals(batch,second.get());
        }
        write("/production/"+batch+"/cancel","'reason':'stop'",200);stock(p,2);
        assertEquals("LOW_STOCK",db.queryForObject("select status from products_on_hand where id=?",String.class,p));
        long sale=draft(p,2);
        write("/sales/"+sale+"/confirm","",200);
        write("/sales/"+sale+"/cancel","'reason':'error'",200);stock(p,2);
        write("/products/"+p+"/status","'active':false",200);
        write("/sales","'items':[{'productId':"+p+",'quantity':1}]",409);
    }
    @Test void mvcAndAdministration()throws Exception{
        mvc.perform(post("/categories").param("requestId",UUID.randomUUID().toString()).param("name","Group").param("active","true")
            .with(user("owner").roles("ADMIN")).with(csrf())).andExpect(redirectedUrl("/categories"));
        long expense=write("/expenses","'category':'Rent','amount':52,'expenseDate':'2026-02-01','description':'Office','costTreatment':'OPERATING'",201);
        page("/expenses");
        write("/expenses/"+expense+"/void","'reason':'duplicate'",200);
        write("/expenses/"+expense+"/void","'reason':'duplicate'",409);
        write("/settings","'name':'Workshop'",200);
        var secret=UUID.randomUUID()+"Az5";
        long employee=write("/users","'name':'Worker','username':'worker','password':'"+secret+"'",201);
        var session=(org.springframework.mock.web.MockHttpSession)mvc.perform(post("/login").with(csrf()).param("username","worker").param("password",secret))
            .andExpect(redirectedUrl("/dashboard")).andReturn().getRequest().getSession();
        mvc.perform(post("/api/categories").session(session).with(csrf()).contentType("application/json")
            .content("{\"name\":\"Blocked\",\"requestId\":\""+UUID.randomUUID()+"\"}")).andExpect(status().isForbidden());
        for(String path:List.of("/api/products","/api/inventory/adjustments","/api/expenses","/api/users"))
            mvc.perform(post(path).session(session).with(csrf()).contentType("application/json")
                .content("{\"requestId\":\""+UUID.randomUUID()+"\"}")).andExpect(status().isForbidden());
        mvc.perform(patch("/api/returns/1/approve").session(session).with(csrf()).contentType("application/json")
            .content("{\"requestId\":\""+UUID.randomUUID()+"\"}")).andExpect(status().isForbidden());
        var next=UUID.randomUUID()+"Az5";
        mvc.perform(post("/account/password").session(session).with(csrf()).param("requestId",UUID.randomUUID().toString())
            .param("currentPassword",secret).param("password",next)).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/api/products").session(session)).andExpect(status().isUnauthorized());
        mvc.perform(post("/login").with(csrf()).param("username","worker").param("password",next)).andExpect(redirectedUrl("/dashboard"));
        write("/users/"+employee+"/status","'active':false",200);
        mvc.perform(post("/login").with(csrf()).param("username","worker").param("password",next)).andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/logout").with(csrf()).with(user("owner"))).andExpect(redirectedUrl("/login"));
    }
}

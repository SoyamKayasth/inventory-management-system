package com.business.inventory;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// A separate context gives this committed fixture its own disposable cluster.
@SpringBootTest(properties="ipms.capacity-test=true")
class CapacityTests extends TestDatabase {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate db;

    @Test void concurrentInventoryReads() throws Exception {
        var mvc=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        long category=db.queryForObject("insert into categories(name) values('Capacity') returning id",Long.class);
        db.update("""
            with products_inserted as (
              insert into products(sku,name,category_id,unit,selling_price)
              select 'CAP-'||n,'Capacity test '||n,?,'pcs',10 from generate_series(1,10000) n returning id
            ) insert into inventory(product_id) select id from products_inserted
            """,category);
        mvc.perform(get("/inventory").with(user("warmup").roles("EMPLOYEE"))).andExpect(status().isOk());
        long start=System.nanoTime();
        org.junit.jupiter.api.Assertions.assertEquals(10000,db.queryForObject("select count(*) from products_on_hand",Integer.class));
        long countMs=(System.nanoTime()-start)/1000000;
        var barrier=new CyclicBarrier(20);
        List<Long> times=new ArrayList<>();
        try(var workers=Executors.newFixedThreadPool(20)){
            var jobs=new ArrayList<Future<Long>>();
            for(int i=0;i<20;i++){
                int n=i;
                jobs.add(workers.submit(()->{
                    barrier.await(30,TimeUnit.SECONDS);
                    long begin=System.nanoTime();
                    mvc.perform(get("/inventory?page="+n).with(user("reader"+n).roles("EMPLOYEE")))
                        .andExpect(status().isOk());
                    return (System.nanoTime()-begin)/1000000;
                }));
            }
            for(var job:jobs)times.add(job.get(60,TimeUnit.SECONDS));
        }
        Collections.sort(times);
        System.out.printf("Capacity 10000 rows, count %d ms, 20 reads median %d ms p95 %d ms max %d ms%n",
            countMs,(times.get(9)+times.get(10))/2,times.get(18),times.get(19));
    }
}

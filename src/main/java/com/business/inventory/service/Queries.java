package com.business.inventory.service;

import com.business.inventory.dto.request.Command;
import com.business.inventory.repository.Database;
import com.business.inventory.security.Actor;
import static com.business.inventory.dto.request.Command.need;
import static com.business.inventory.repository.Database.require;
import static com.business.inventory.enums.StockMovementType.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import java.math.*;

@Service
@Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
public class Queries {
    private final Database db;
    private final Reports reports;
    private final Clock clock;
    public Queries(Database db,Reports reports,Clock clock){this.db=db;this.reports=reports;this.clock=clock;}
    private String source(String group){
        if(Set.of("expenses","audit","users","settings").contains(group))Actor.restrict();
        return switch(group){
            case "products" -> "select p.*"+(Actor.admin()?",x.manufacturing_cost":"")+" from products_on_hand p join products x using(id)";
            case "categories","customers" -> "select * from "+group;
            case "expenses" -> "select e.*,v.reason void_reason from expenses e left join expense_voids v on v.expense_id=e.id";
            case "inventory" -> "select * from products_on_hand";
            case "movements" -> "select m.*,p.sku from stock_movements m join products p on m.product_id=p.id";
            case "production" -> """
                select b.id,b.batch_number,b.product_id,p.sku,p.name,b.planned_quantity,b.completed_quantity,b.rejected_quantity,
                b.cancelled_quantity,planned_quantity-completed_quantity-rejected_quantity-cancelled_quantity remaining,
                production_status status,scheduled_date,start_date,completion_date,reason
                """+(Actor.admin()?",total_cost":"")+" from production_batches b join products p on p.id=b.product_id";
            case "sales" -> """
                select s.id,s.invoice_number,s.customer_id,coalesce(c.name,'Walk-in') customer,s.sale_status status,s.payment_status,
                s.subtotal,s.discount,s.total_amount,b.paid,b.net,b.due,s.sale_date,s.created_at,s.reason
                from sales s left join customers c on c.id=s.customer_id join sale_balances b on b.id=s.id
                """;
            case "returns" -> """
                select r.id,r.sale_id,s.invoice_number,i.sale_item_id,i.quantity,i.condition,r.reason,r.return_status status,
                r.refund_amount,r.created_at,r.approved_at from product_returns r join return_items i on r.id=i.return_id
                join sales s on s.id=r.sale_id
                """;
            case "damages" -> "select d.*,p.sku from damage_records d join products p on p.id=d.product_id";
            case "users" -> "select id,username,display_name,role,active from users";
            case "audit" -> "select a.*,u.username from audit_logs a left join users u on u.id=a.actor_id";
            case "settings" -> "select * from system_settings";
            default -> throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Page not found");
        };
    }
    public String business(){return db.sql().queryForObject("select coalesce(max(value),'IPMS') from system_settings where key='business_name'",String.class);}
    public Map<String,Object> read(String path,Long id,Map<String,String> f){
        int size=Math.clamp(Integer.parseInt(f.getOrDefault("size","20")),1,100);
        long offset=(long)size*Math.max(0,Integer.parseInt(f.getOrDefault("page","0")));
        if(path.equals("dashboard")||path.equals("reports")||path.startsWith("reports/"))
            return reports.summary(path.substring(path.lastIndexOf('/')+1),f,size,offset);
        String group=path.equals("inventory/movements")?"movements":path.split("/")[0];
        String query="select * from ("+source(group)+") data where true";
        var args=new ArrayList<Object>();
        if(id!=null){
            var item=db.one(query+" and id=?",id);
            if(group.equals("production"))history(item,"entries","select * from production_entries where batch_id=?",id,size,offset);
            if(group.equals("inventory"))history(item,"movements","select * from stock_movements where product_id=?",id,size,offset);
            if(group.equals("sales")){
                if(path.equals("sales/receipt"))require(item.get("sale_date")!=null,"Confirm the sale before printing a receipt");
                item.put("items",db.rows("""
                    select i.id,i.product_id,p.name,p.sku,i.quantity,i.unit_price,i.subtotal,i.allocated_discount
                    from sale_items i join products p on p.id=i.product_id where sale_id=? order by i.product_id
                    """,id));
                history(item,"payments","select amount,method,kind,recorded_at from payments where sale_id=?",id,size,offset);
            }
            return item;
        }
        if(!f.getOrDefault("q","").isBlank()){
            query+=" and cast(row_to_json(data) as text) ilike ?";
            args.add("%"+f.get("q")+"%");
        }
        if(path.equals("inventory/low-stock"))query+=" and active and status='LOW_STOCK'";
        if(path.equals("inventory/out-of-stock"))query+=" and active and status='OUT_OF_STOCK'";
        for(String key:List.of("status","category_id","customer_id","active","product_id","category")){
            if(f.getOrDefault(key,"").isBlank())continue;
            query+=" and (row_to_json(data)->>'"+key+"')=?";
            args.add(f.get(key));
        }
        if(Set.of("sales","expenses").contains(group)){
            String date=group.equals("sales")?"coalesce(sale_date,created_at)":"expense_date";
            LocalDate from=null;
            for(String k:List.of("from","to")){
                if(f.getOrDefault(k,"").isBlank())continue;
                var day=LocalDate.parse(f.get(k));
                if(k.equals("from"))from=day;
                else{
                    if(from!=null&&from.isAfter(day))throw new IllegalArgumentException();
                    day=day.plusDays(1);
                }
                query+=" and "+date+(k.equals("from")?" >= ?":" < ?");
                args.add(group.equals("sales")?day.atStartOfDay(clock.getZone()).toOffsetDateTime():day);
            }
        }
        query+=("asc".equals(f.get("sort"))?" order by id asc":" order by id desc")+" limit ? offset ?";
        args.add(size+1);args.add(offset);
        var list=db.rows(query,args.toArray());
        return Map.of("rows",list.subList(0,Math.min(size,list.size())),"hasNext",list.size()>size,"size",size,"page",offset/size);
    }
    private void history(Map<String,Object> target,String key,String query,long id,int size,long offset){
        var rows=db.rows(query+" order by id desc limit ? offset ?",id,size+1,offset);
        target.put(key,rows.subList(0,Math.min(size,rows.size())));
        target.put("hasNext",rows.size()>size);
    }
}

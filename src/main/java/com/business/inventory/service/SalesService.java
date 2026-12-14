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
class SalesService {
    private final Database db;
    private final InventoryService stock;
    SalesService(Database db,InventoryService stock){this.db=db;this.stock=stock;}

    static BigDecimal share(BigDecimal amount,BigDecimal part,BigDecimal whole){
        return whole.signum()==0?BigDecimal.ZERO:amount.multiply(part).divide(whole,2,RoundingMode.HALF_UP);
    }
    private record Item(long product,int quantity,BigDecimal price,BigDecimal cost,BigDecimal subtotal){}
    private long draft(Command c,long actor){
        if(c.customerId()!=null)db.one("select id from customers where id=? and active for share",c.customerId());
        var products=new TreeMap<Long,Integer>();
        for(var line:need(c.items()))
            require(products.put(line.productId(),line.quantity())==null,"Duplicate product");
        var items=new ArrayList<Item>();
        BigDecimal total=BigDecimal.ZERO;
        for(var line:products.entrySet()){
            var p=stock.product(line.getKey(),true);
            var price=(BigDecimal)p.get("selling_price");
            var value=price.multiply(BigDecimal.valueOf(line.getValue()));
            total=total.add(value);
            items.add(new Item(line.getKey(),line.getValue(),price,(BigDecimal)p.get("manufacturing_cost"),value));
        }
        var discount=Objects.requireNonNullElse(c.discount(),BigDecimal.ZERO);
        require(discount.compareTo(total)<=0,"Discount exceeds subtotal");
        long sale=db.id("""
            insert into sales(invoice_number,request_id,customer_id,subtotal,discount,total_amount,sale_status,payment_status,sold_by)
            values(?,?,?,?,?,?,'DRAFT','PENDING',?)
            ""","S-"+c.requestId(),c.requestId(),c.customerId(),total,discount,total.subtract(discount),actor);
        BigDecimal cumulative=BigDecimal.ZERO,allocated=BigDecimal.ZERO;
        for(var i:items){
            cumulative=cumulative.add(i.subtotal);
            var through=share(discount,cumulative,total);
            db.id("""
                insert into sale_items(sale_id,product_id,quantity,unit_price,unit_cost,subtotal,allocated_discount)
                values(?,?,?,?,?,?,?)
                """,sale,i.product,i.quantity,i.price,i.cost,i.subtotal,through.subtract(allocated));
            allocated=through;
        }
        return sale;
    }
    Map<String,Object> lock(long sale){return db.one("select * from sales where id=? for update",sale);}
    long execute(String action,long id,Command c,long actor){
        if(action.equals("sales"))return draft(c,actor);
        var sale=lock(id);
        var status=sale.get("sale_status");
        if(action.equals("sales/payments")){
            require(!Set.of("DRAFT","CANCELLED").contains(status),"Sale is not confirmed");
            boolean refund="REFUND".equals(c.kind());
            if(refund)Actor.restrict();
            else require(c.kind()==null||c.kind().equals("RECEIPT"),"Unknown payment kind");
            var balance=balance(id);
            BigDecimal due=(BigDecimal)balance.get("due");
            require(need(c.amount()).compareTo(refund?due.negate():due)<=0,"Amount exceeds balance");
            db.id("insert into payments(sale_id,request_id,amount,method,kind,recorded_by) values(?,?,?,?,?,?)",
                id,c.requestId(),c.amount(),need(c.method()),refund?"REFUND":"RECEIPT",actor);
            refresh(id);
            return id;
        }
        boolean confirm=action.equals("sales/confirm");
        if(confirm)require(status.equals("DRAFT"),"Only drafts can be confirmed");
        else {
            Actor.restrict();
            need(c.reason());
            require(action.equals("sales/cancel")&&Set.of("DRAFT","COMPLETED").contains(status)&&
                db.sql().queryForObject("""
                    select not exists(select from payments where sale_id=?) and
                    not exists(select from product_returns where sale_id=? and return_status<>'REJECTED')
                    """,Boolean.class,id,id),"Paid or returned sale cannot be cancelled");
        }
        if(confirm||status.equals("COMPLETED")){
            for(var line:db.rows("select * from sale_items where sale_id=? order by product_id",id)){
                long product=(long)line.get("product_id");
                var p=stock.product(product,confirm);
                if(confirm){
                    require(p.get("selling_price").equals(line.get("unit_price")),"Price changed. Review and create a new draft.");
                    db.sql().update("update sale_items set unit_cost=? where id=?",p.get("manufacturing_cost"),line.get("id"));
                }
                stock.move(product,confirm?SALE_OUT:SALE_REVERSAL,(int)line.get("quantity"),"SALE",id,c.reason(),actor);
            }
        }
        if(confirm){
            db.sql().update("update sales set sale_status='COMPLETED',sale_date=clock_timestamp(),sold_by=?,updated_at=now() where id=?",actor,id);
            refresh(id);
        }else db.sql().update("update sales set sale_status='CANCELLED',reason=?,cancelled_at=clock_timestamp(),updated_at=now() where id=?",c.reason(),id);
        return id;
    }
    Map<String,Object> balance(long sale){
        return db.one("select * from sale_balances where id=?",sale);
    }
    void refresh(long sale){
        db.sql().update("""
            update sales s set payment_status=case when b.net=0 and b.paid=0 and s.sale_status='RETURNED' then 'REFUNDED'
                when b.due<=0 then 'PAID' when b.paid=0 then 'PENDING' else 'PARTIALLY_PAID' end,updated_at=now()
            from sale_balances b where b.id=s.id and s.id=?
            """,sale);
    }
}

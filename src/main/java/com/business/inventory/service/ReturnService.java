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
class ReturnService {
    private final Database db;
    private final SalesService sales;
    private final InventoryService stock;
    ReturnService(Database db,SalesService sales,InventoryService stock){this.db=db;this.sales=sales;this.stock=stock;}
    long execute(String action,long id,Command c,long actor){
        if(action.equals("damages")){
            stock.product(need(c.productId()),false);
            long damage=db.id("""
                insert into damage_records(product_id,quantity,source,reason,recorded_by,request_id)
                values(?,?,'ON_HAND',?,?,?)
                """,c.productId(),need(c.quantity()),need(c.reason()),actor,c.requestId());
            stock.move(c.productId(),DAMAGE_OUT,c.quantity(),"DAMAGE",damage,c.reason(),actor);
            return damage;
        }
        boolean request=action.equals("returns");
        if(!request)Actor.restrict();
        long sale=request?need(c.saleId()):(long)db.one("select sale_id from product_returns where id=?",id).get("sale_id");
        var status=sales.lock(sale).get("sale_status");
        Map<String,Object> row;
        if(request){
            row=Map.of("sale_item_id",need(c.saleItemId()),"quantity",need(c.quantity()),"condition",need(c.condition()));
        }else{
            row=db.one("""
                select r.return_status,r.reason,i.* from product_returns r join return_items i on i.return_id=r.id
                where r.id=? for update
                """,id);
            require(row.get("return_status").equals("PENDING"),"Already reviewed");
            if(action.equals("returns/reject")){
                db.sql().update("update product_returns set return_status='REJECTED',approved_by=? where id=?",actor,id);
                return id;
            }
            require(action.equals("returns/approve"),"Unknown action");
        }
        require(Set.of("COMPLETED","PARTIALLY_RETURNED").contains(status),"Sale cannot be returned");
        var line=db.one("""
            select s.*,coalesce((select sum(i.quantity) from return_items i join product_returns r on i.return_id=r.id
            where i.sale_item_id=s.id and r.return_status='APPROVED'),0) as previous
            from sale_items s where s.id=? and sale_id=?
            """,row.get("sale_item_id"),sale);
        int qty=(int)row.get("quantity"),sold=(int)line.get("quantity");
        long previous=(long)line.get("previous");
        require(previous+qty<=sold,"Return exceeds remaining quantity");
        if(request){
            long ret=db.id("""
                insert into product_returns(sale_id,request_id,return_status,reason,requested_by) values(?,?,'PENDING',?,?)
                """,sale,c.requestId(),need(c.reason()),actor);
            db.id("insert into return_items(return_id,sale_item_id,quantity,condition) values(?,?,?,?)",ret,c.saleItemId(),qty,c.condition());
            return ret;
        }
        var net=((BigDecimal)line.get("subtotal")).subtract((BigDecimal)line.get("allocated_discount"));
        var credit=SalesService.share(net,BigDecimal.valueOf(previous+qty),BigDecimal.valueOf(sold))
            .subtract(SalesService.share(net,BigDecimal.valueOf(previous),BigDecimal.valueOf(sold)));
        long product=(long)line.get("product_id");
        String reason=(String)row.get("reason");
        if(row.get("condition").equals("RESELLABLE"))stock.move(product,RETURN_IN,qty,"RETURN",id,reason,actor);
        else db.id("""
            insert into damage_records(product_id,quantity,source,return_item_id,reason,recorded_by,request_id)
            values(?,?,'RETURN',?,?,?,?)
            """,product,qty,row.get("id"),reason,actor,c.requestId());
        db.sql().update("update return_items set allocated_refund=? where return_id=?",credit,id);
        db.sql().update("""
            update product_returns set return_status='APPROVED',approved_by=?,approved_at=clock_timestamp(),refund_amount=? where id=?
            """,actor,credit,id);
        db.sql().update("""
            update sales set sale_status=case when (select sum(quantity) from sale_items where sale_id=?)=
            (select sum(quantity) from return_items i join product_returns r on i.return_id=r.id
            where r.sale_id=? and return_status='APPROVED') then 'RETURNED' else 'PARTIALLY_RETURNED' end where id=?
            """,sale,sale,sale);
        sales.refresh(sale);
        return id;
    }
}

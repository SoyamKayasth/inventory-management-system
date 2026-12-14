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
class ProductionService {
    private final Database db;
    private final InventoryService stock;
    private final Clock clock;
    ProductionService(Database db,InventoryService stock,Clock clock){this.db=db;this.stock=stock;this.clock=clock;}
    long execute(String action,long id,Command c,long actor){
        var today=LocalDate.now(clock);
        if(c.totalCost()!=null)Actor.restrict();
        if(action.equals("production")){
            stock.product(need(c.productId()),true);
            boolean start=Boolean.TRUE.equals(c.start());
            return db.id("""
                insert into production_batches(batch_number,product_id,planned_quantity,production_status,
                    scheduled_date,start_date,total_cost,created_by) values(?,?,?,?,?,?,?,?)
                ""","B-"+c.requestId(),c.productId(),need(c.plannedQuantity()),start?"IN_PROGRESS":"PLANNED",
                c.scheduledDate(),start?today:null,c.totalCost(),actor);
        }
        var batch=db.one("""
            select product_id,production_status,planned_quantity-completed_quantity-rejected_quantity-cancelled_quantity as remaining
            from production_batches where id=? for update
            """,id);
        long product=(long)batch.get("product_id");
        int left=(int)batch.get("remaining");
        String status=(String)batch.get("production_status");
        require(left>0,"Batch is closed");
        switch(action){
            case "production/start" -> {
                require(status.equals("PLANNED"),"Batch already started");
                stock.product(product,true);
                db.sql().update("update production_batches set production_status='IN_PROGRESS',start_date=?,updated_at=now() where id=?",today,id);
            }
            case "production/cancel" -> {
                Actor.restrict();
                db.sql().update("""
                    update production_batches set production_status='CANCELLED',reason=?,cancelled_quantity=?,
                    completion_date=?,updated_at=now() where id=?
                    """,need(c.reason()),left,today,id);
            }
            case "production/entries" -> {
                require(!status.equals("PLANNED"),"Start the batch first");
                int good=Objects.requireNonNullElse(c.acceptedQuantity(),0);
                int bad=Objects.requireNonNullElse(c.rejectedQuantity(),0);
                long processed=(long)good+bad;
                require(processed>0&&processed<=left,"Output must be between 1 and "+left);
                long entry=db.id("""
                    insert into production_entries(batch_id,request_id,accepted_quantity,rejected_quantity,recorded_by)
                    values(?,?,?,?,?)
                    """,id,c.requestId(),good,bad,actor);
                if(good>0)stock.move(product,PRODUCTION_IN,good,"ENTRY",entry,null,actor);
                db.sql().update("""
                    update production_batches set completed_quantity=completed_quantity+?,rejected_quantity=rejected_quantity+?,
                    production_status=?,completion_date=?,total_cost=coalesce(?,total_cost),updated_at=now() where id=?
                    """,good,bad,left==processed?"COMPLETED":"PARTIALLY_COMPLETED",left==processed?today:null,c.totalCost(),id);
            }
            default -> throw new IllegalArgumentException();
        }
        return id;
    }
}

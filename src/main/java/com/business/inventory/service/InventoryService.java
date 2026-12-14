package com.business.inventory.service;

import com.business.inventory.repository.Database;
import com.business.inventory.enums.StockMovementType;
import static com.business.inventory.repository.Database.require;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.util.Map;

@Service
@Transactional(propagation=Propagation.MANDATORY)
public class InventoryService {
    private final Database db;
    public InventoryService(Database db){this.db=db;}
    void initialize(long product){db.sql().update("insert into inventory(product_id) values(?)",product);}
    Map<String,Object> product(long id,boolean active){
        var row=db.one("select * from products where id=? for update",id);
        require(!active||Boolean.TRUE.equals(row.get("active")),"Inactive product");
        return row;
    }
    void move(long product, StockMovementType type,int qty,String source,long reference,String reason,long actor){
        product(product,false);
        var row=db.one("select available_quantity,version from inventory where product_id=? for update",product);
        int before=(int)row.get("available_quantity");
        require(qty>0,"Positive quantity required");
        if(type==StockMovementType.OPENING_STOCK)require((long)row.get("version")==0,"Stock activity already exists");
        long after=(long)before+switch(type){
            case DAMAGE_OUT,SALE_OUT,ADJUSTMENT_OUT -> -qty;
            default -> qty;
        };
        require(after>=0&&after<=Integer.MAX_VALUE,"Insufficient stock or stock limit exceeded");
        db.sql().update("update inventory set available_quantity=?,version=version+1,last_updated=clock_timestamp() where product_id=?",after,product);
        db.sql().update("""
            insert into stock_movements(product_id,movement_type,quantity,stock_before,stock_after,reference_type,reference_id,remarks,performed_by)
            values(?,?,?,?,?,?,?,?,?)
            """,product,type.name(),qty,before,after,source,reference,reason,actor);
    }
}

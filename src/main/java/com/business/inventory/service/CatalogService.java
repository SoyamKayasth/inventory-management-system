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
class CatalogService {
    private final Database db;
    private final InventoryService stock;
    CatalogService(Database db,InventoryService stock){this.db=db;this.stock=stock;}
    long save(String action,long id,Command c,long actor,long operation){
        Actor.restrict();
        switch(action){
            case "categories","categories/edit" -> {
                String name=need(c.name()).strip();
                if(id==0)return db.id("insert into categories(name,description,active) values(?,?,?)",name,c.description(),c.enabled());
                return db.id("update categories set name=?,description=?,active=?,updated_at=now() where id=?",name,c.description(),c.enabled(),id);
            }
            case "products/status" -> {
                stock.product(id,false);
                return db.id("update products set active=?,updated_at=now() where id=?",need(c.active()),id);
            }
            case "products","products/edit" -> {
                String sku=need(c.sku()).strip().toUpperCase(Locale.ROOT);
                String name=need(c.name()).strip();
                need(c.sellingPrice());need(c.minimumStock());need(c.unit());
                db.one("select id from categories where id=? and active for share",need(c.categoryId()));
                if(id!=0){
                    stock.product(id,false);
                    return db.id("""
                        update products set sku=?,name=?,category_id=?,description=?,unit=?,manufacturing_cost=?,
                        selling_price=?,minimum_stock=?,active=?,updated_at=now() where id=?
                        """,sku,name,c.categoryId(),c.description(),c.unit(),c.manufacturingCost(),c.sellingPrice(),c.minimumStock(),c.enabled(),id);
                }
                long product=db.id("""
                    insert into products(sku,name,category_id,description,unit,manufacturing_cost,selling_price,minimum_stock,active)
                    values(?,?,?,?,?,?,?,?,?)
                    """,sku,name,c.categoryId(),c.description(),c.unit(),c.manufacturingCost(),c.sellingPrice(),c.minimumStock(),c.enabled());
                stock.initialize(product);
                return product;
            }
            case "inventory/opening-stock","inventory/adjustments" -> {
                var type=action.endsWith("opening-stock")?OPENING_STOCK:switch(need(c.direction())){
                    case "IN" -> ADJUSTMENT_IN;
                    case "OUT" -> ADJUSTMENT_OUT;
                    default -> throw new IllegalArgumentException();
                };
                stock.move(need(c.productId()),type,need(c.quantity()),"REQUEST",operation,need(c.reason()),actor);
                return c.productId();
            }
            default -> throw new IllegalArgumentException();
        }
    }
}

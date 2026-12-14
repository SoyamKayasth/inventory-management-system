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

import com.business.inventory.config.SecurityConfig;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.ObjectMapper;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

@Service
public class Operations {
    private final Database db;
    private final CatalogService catalog;
    private final ProductionService production;
    private final SalesService sales;
    private final ReturnService returns;
    private final BCryptPasswordEncoder passwords;
    private final ObjectMapper json;
    public Operations(Database db,CatalogService catalog,ProductionService production,SalesService sales,
                      ReturnService returns,BCryptPasswordEncoder passwords,ObjectMapper json){
        this.db=db;this.catalog=catalog;this.production=production;this.sales=sales;
        this.returns=returns;this.passwords=passwords;this.json=json;
    }

    @Transactional
    public long execute(String action,long id,Command c){
        long actor=db.actor();
        String group=action.split("/")[0];
        if(Set.of("users","settings","expenses","products","categories","inventory").contains(group)
                ||action.endsWith("/approve")||action.endsWith("/reject")||action.endsWith("/cancel"))Actor.restrict();
        boolean secret=c.password()!=null||c.currentPassword()!=null;
        String hash;
        try{
            hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(
                (action+":"+id+":"+json.writeValueAsString(c)).getBytes(StandardCharsets.UTF_8)));
        }catch(java.security.NoSuchAlgorithmException ex){throw new IllegalStateException(ex);}
        int inserted=db.sql().update("""
            insert into operation_requests(request_id,actor_id,fingerprint) values(?,?,?) on conflict do nothing
            """,c.requestId(),actor,secret?passwords.encode(hash):hash);
        var op=db.one("select * from operation_requests where request_id=?",c.requestId());
        if(inserted==0){
            String previous=(String)op.get("fingerprint");
            require(actor==(long)op.get("actor_id")&&(secret?passwords.matches(hash,previous):hash.equals(previous)),"Request ID conflict");
            return (long)op.get("result_id");
        }
        long result=switch(group){
            case "categories","products","inventory" -> catalog.save(action,id,c,actor,(long)op.get("id"));
            case "production" -> production.execute(action,id,c,actor);
            case "sales" -> sales.execute(action,id,c,actor);
            case "damages","returns" -> returns.execute(action,id,c,actor);
            default -> administration(action,id,c,actor);
        };
        db.sql().update("update operation_requests set result_id=? where id=?",result,op.get("id"));
        var summary=new LinkedHashMap<String,Object>();
        summary.put("operation",op.get("id"));
        if(c.reason()!=null)summary.put("reason",c.reason());
        if(c.active()!=null)summary.put("active",c.active());
        if(c.quantity()!=null)summary.put("quantity",c.quantity());
        if(c.acceptedQuantity()!=null)summary.put("accepted",c.acceptedQuantity());
        if(c.rejectedQuantity()!=null)summary.put("rejected",c.rejectedQuantity());
        db.sql().update("insert into audit_logs(actor_id,action,entity_type,entity_id,details) values(?,?,?,?,?)",
            actor,action,group,result,json.writeValueAsString(summary));
        return result;
    }
    private long administration(String action,long id,Command c,long actor){
        switch(action){
            case "account/password":
                var existing=db.one("select password_hash from users where id=? for update",actor);
                require(passwords.matches(need(c.currentPassword()),(String)existing.get("password_hash")),"Current password incorrect");
                SecurityConfig.validate(Actor.name(),c.password());
                return db.id("update users set password_hash=?,revision=revision+1,updated_at=now() where id=?",passwords.encode(c.password()),actor);
            case "customers":
                return db.id("insert into customers(name,phone,email,address,active) values(?,?,?,?,?)",need(c.name()),c.phone(),c.email(),c.address(),c.enabled());
            case "customers/edit":
                return db.id("update customers set name=?,phone=?,email=?,address=?,active=?,updated_at=now() where id=?",
                    need(c.name()),c.phone(),c.email(),c.address(),c.enabled(),id);
        }
        Actor.restrict();
        return switch(action){
            case "users" -> {
                var username=SecurityConfig.normalize(need(c.username()));
                SecurityConfig.validate(username,c.password());
                yield db.id("insert into users(username,password_hash,display_name,role) values(?,?,?,'EMPLOYEE')",username,passwords.encode(c.password()),need(c.name()));
            }
            case "users/status" -> db.id("update users set active=?,revision=revision+1,updated_at=now() where id=? and role='EMPLOYEE'",need(c.active()),id);
            case "users/reset" -> {
                SecurityConfig.validate("employee",c.password());
                yield db.id("update users set password_hash=?,revision=revision+1,updated_at=now() where id=? and role='EMPLOYEE'",passwords.encode(c.password()),id);
            }
            case "settings" -> db.id("""
                insert into system_settings(key,value,updated_by) values('business_name',?,?)
                on conflict(key) do update set value=excluded.value,updated_by=excluded.updated_by,updated_at=now()
                """,need(c.name()),actor);
            case "expenses/void" -> {
                db.one("select id from expenses where id=? for update",id);
                db.id("insert into expense_voids(expense_id,reason,actor_id) values(?,?,?)",id,need(c.reason()),actor);
                yield id;
            }
            case "expenses" -> db.id("""
                insert into expenses(category,amount,expense_date,description,production_batch_id,cost_treatment,created_by)
                values(?,?,?,?,?,?,?)
                """,need(c.category()),need(c.amount()),need(c.expenseDate()),need(c.description()),c.productionBatchId(),need(c.costTreatment()),actor);
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Unknown operation");
        };
    }
}

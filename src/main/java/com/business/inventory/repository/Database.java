package com.business.inventory.repository;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Repository
public class Database {
    private final JdbcTemplate sql;
    public JdbcTemplate sql(){return sql;}
    public Database(JdbcTemplate sql){this.sql=sql;}
    public long id(String query,Object... args){return sql.queryForObject(query+" returning id",Long.class,args);}
    public List<Map<String,Object>> rows(String query,Object... args){return sql.queryForList(query,args);}
    public Map<String,Object> one(String query,Object... args){
        return rows(query,args).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found"));
    }
    public long actor(){return sql.queryForObject("select id from users where username=? and active",Long.class,com.business.inventory.security.Actor.name());}
    public static void require(boolean ok,String reason){
        if(!ok)throw new ResponseStatusException(HttpStatus.CONFLICT,reason);
    }
}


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
public class Reports {
    private final Clock clock;
    private final Database db;
    public Reports(Clock clock,Database db){this.clock=clock;this.db=db;}
    private static final String totals="""
        coalesce(sum(manufactured),0) manufactured,coalesce(sum(rejected),0) rejected,
        coalesce(sum(sold),0) gross_sold,coalesce(sum(returned),0) returned,
        coalesce(sum(reversed),0) reversed,coalesce(sum(sold-returned-reversed),0) net_sold,
        coalesce(sum(damaged),0) damaged
        """;
    public Map<String,Object> summary(String type,Map<String,String> filters,int limit,long offset){
        if(Set.of("profit","expenses").contains(type))Actor.restrict();
        LocalDate now=LocalDate.now(clock);
        LocalDate from=switch(filters.getOrDefault("period","month")){
            case "day" -> now;
            case "week" -> now.with(DayOfWeek.MONDAY);
            case "year" -> now.withDayOfYear(1);
            case "month" -> now.withDayOfMonth(1);
            case "custom" -> LocalDate.parse(need(filters.get("from")));
            default -> throw new IllegalArgumentException();
        };
        if(!filters.getOrDefault("from","").isBlank())from=LocalDate.parse(filters.get("from"));
        LocalDate to=filters.getOrDefault("to","").isBlank()?now:LocalDate.parse(filters.get("to"));
        if(to.isBefore(from)||to.isAfter(from.plusYears(10)))throw new IllegalArgumentException("Invalid date interval");
        var zone=clock.getZone();
        var start=from.atStartOfDay(zone).toOffsetDateTime();
        var end=to.plusDays(1).atStartOfDay(zone).toOffsetDateTime();
        String range=" from events where event_time>=? and event_time<? ";
        var out=new LinkedHashMap<String,Object>();
        out.put("from",from);out.put("to",to);
        out.put("flow",db.one("select "+totals+range,start,end));
        out.put("current",db.one("""
            select count(*) filter(where active) active_products,count(*) registered,
             coalesce(sum(available_quantity),0) available,
             count(*) filter(where active and status='LOW_STOCK') low_stock,
             count(*) filter(where active and status='OUT_OF_STOCK') out_of_stock,
             (select coalesce(sum(planned_quantity-completed_quantity-rejected_quantity-cancelled_quantity),0)
              from production_batches where production_status in ('IN_PROGRESS','PARTIALLY_COMPLETED')) wip
            from products_on_hand
            """));
        var products=db.rows("""
            select p.id,p.sku,p.name,p.available_quantity,p.status,e.* from products_on_hand p left join
            (select product_id as item,
            """+totals+range+"group by product_id) e on e.item=p.id order by p.id limit ? offset ?",start,end,limit+1,offset);
        out.put("products",products.subList(0,Math.min(limit,products.size())));
        out.put("hasNext",products.size()>limit);
        out.put("trend",db.rows("select date_trunc(?, event_time at time zone ?) as period,"+totals+range+
            "group by 1 order by 1",from.plusDays(60).isBefore(to)?"month":"day",zone.getId(),start,end));
        if(Actor.admin()){
            var money=db.one("""
                select coalesce(sum(revenue),0) net_revenue,coalesce(sum(-revenue) filter(where returned>0),0) credits,
                coalesce(sum(-revenue) filter(where reversed>0),0) reversals,
                case when count(*)=count(cost) then coalesce(sum(cost),0) end estimated_cogs
                """+range,start,end);
            money.putAll(db.one("""
                select coalesce(sum(amount) filter(where kind='RECEIPT'),0) collected,
                coalesce(sum(amount) filter(where kind='REFUND'),0) refunded
                from payments where recorded_at>=? and recorded_at<?
                """,start,end));
            money.putAll(db.one("""
                select coalesce(sum(amount),0) expenses,coalesce(sum(amount) filter(where cost_treatment='OPERATING'),0) operating
                from expenses where expense_date between ? and ? and not exists
                    (select 1 from expense_voids v where v.expense_id=expenses.id)
                """,from,to));
            var cost=(BigDecimal)money.get("estimated_cogs");
            if(cost!=null){
                var profit=((BigDecimal)money.get("net_revenue")).subtract(cost);
                money.put("gross_profit",profit);
                money.put("estimated_profit",profit.subtract((BigDecimal)money.get("operating")));
            }else money.put("estimated_profit","Unknown — missing cost");
            out.put("finance",money);
        }
        if(type.equals("dashboard")){
            out.put("alerts",db.rows("select id,sku,name,status,available_quantity from products_on_hand where active and status<>'IN_STOCK' order by available_quantity,id limit 8"));
            out.put("pending",db.rows("select id,batch_number,production_status from production_batches where production_status not in ('COMPLETED','CANCELLED') order by id desc limit 6"));
            out.put("recentSales",db.rows("select id,invoice_number,sale_date from sales where sale_date is not null order by sale_date desc limit 6"));
            out.put("recentOutput",db.rows("select batch_id,accepted_quantity,rejected_quantity,recorded_at from production_entries order by recorded_at desc limit 6"));
        }
        return out;
    }
}

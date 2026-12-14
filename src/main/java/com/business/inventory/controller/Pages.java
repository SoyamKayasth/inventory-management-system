package com.business.inventory.controller;

import com.business.inventory.service.*;
import com.business.inventory.dto.request.Command;
import com.business.inventory.security.Actor;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.http.*;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;

@Controller
public class Pages {
    private final Queries queries;
    private final Operations operations;
    private final ObjectMapper mapper;
    private final Validator validator;
    public Pages(Queries queries,Operations operations,ObjectMapper mapper,Validator validator){
        this.queries=queries;this.operations=operations;this.mapper=mapper;this.validator=validator;
    }
    @GetMapping("/") String home(){return "redirect:/dashboard";}
    @GetMapping("/login") String login(){return "auth/login";}
    private String pattern(HttpServletRequest req){
        return req.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE).toString().substring(1).replace("/{id}","");
    }
    @GetMapping({"/dashboard","/products","/products/add","/products/{id}/edit","/categories","/categories/{id}/edit",
        "/customers","/customers/{id}/edit","/inventory","/inventory/{id}","/inventory/movements","/inventory/adjustments",
        "/production","/production/create","/production/{id}","/sales","/sales/create","/sales/{id}","/sales/{id}/receipt",
        "/expenses","/audit","/settings","/returns","/damages","/users","/reports","/account/password"})
    String page(HttpServletRequest req,Model m,@PathVariable(required=false) Long id,@RequestParam Map<String,String> filters){
        String path=pattern(req),group=path.split("/")[0];
        if(path.equals("categories/edit"))Actor.restrict();
        m.addAttribute("admin",Actor.admin());
        m.addAttribute("business",queries.business());
        m.addAttribute("path",path);
        m.addAttribute("group",group);
        m.addAttribute("id",id);
        m.addAttribute("filters",filters);
        m.addAttribute("uri",req.getRequestURI());
        if(!Set.of("products/add","sales/create","production/create","inventory/adjustments","account/password").contains(path)){
            var data=queries.read(path,id,filters);
            m.addAttribute("data",data);
        }else m.addAttribute("data",Map.of());
        return "workspace";
    }

    @PostMapping({"/products",
        "/products/{id}/edit",
        "/products/{id}/status",
        "/categories",
        "/categories/{id}/edit",
        "/production",
        "/production/{id}/start",
        "/production/{id}/entries",
        "/production/{id}/cancel",
        "/inventory/opening-stock",
        "/inventory/adjustments",
        "/sales",
        "/sales/{id}/confirm",
        "/sales/{id}/cancel",
        "/sales/{id}/payments",
        "/returns",
        "/returns/{id}/approve",
        "/returns/{id}/reject",
        "/damages",
        "/customers",
        "/customers/{id}/edit",
        "/expenses",
        "/users",
        "/users/{id}/status",
        "/users/{id}/reset",
        "/expenses/{id}/void",
        "/account/password",
        "/settings"})
    String write(HttpServletRequest req,@PathVariable(required=false) Long id,
                 @RequestParam MultiValueMap<String,String> fields,RedirectAttributes flash){
        var path=pattern(req);
        var data=new LinkedHashMap<String,Object>();
        fields.forEach((key,values)->{
            if(!key.startsWith("_")&&!values.getFirst().isBlank())data.put(key,values.getFirst());
        });
        if(path.equals("sales")){
            var products=fields.get("lineProduct");
            var quantities=fields.get("lineQuantity");
            var items=new ArrayList<Map<String,String>>();
            if(products==null||quantities==null||products.size()!=quantities.size())throw new IllegalArgumentException();
            for(int i=0;i<products.size();i++)items.add(Map.of("productId",products.get(i),"quantity",quantities.get(i)));
            data.remove("lineProduct");data.remove("lineQuantity");data.put("items",items);
        }
        Command c=mapper.convertValue(data,Command.class);
        if(!validator.validate(c).isEmpty()||id!=null&&id<=0)throw new IllegalArgumentException();
        long result=operations.execute(path,id==null?0:id,c);
        flash.addFlashAttribute("message","Saved successfully");
        String group=path.split("/")[0];
        return switch(group){
            case "production","sales","inventory" -> "redirect:/"+group+"/"+result;
            case "account" -> "redirect:/login";
            default -> "redirect:/"+group;
        };
    }
}

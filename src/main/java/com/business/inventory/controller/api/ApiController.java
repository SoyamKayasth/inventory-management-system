package com.business.inventory.controller.api;

import com.business.inventory.service.*;
import com.business.inventory.dto.request.Command;
import com.business.inventory.security.Actor;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.http.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final Queries queries;
    private final Operations operations;
    public ApiController(Queries queries,Operations operations){this.queries=queries;this.operations=operations;}

    @GetMapping("/csrf")
    public Map<String,String> csrf(org.springframework.security.web.csrf.CsrfToken csrf){
        return Map.of("token",csrf.getToken(),"header",csrf.getHeaderName());
    }
    @GetMapping({"/products",
        "/products/{id}",
        "/categories",
        "/production",
        "/production/{id}",
        "/inventory",
        "/inventory/{id}",
        "/inventory/low-stock",
        "/inventory/out-of-stock",
        "/inventory/movements",
        "/sales",
        "/sales/{id}",
        "/returns",
        "/damages",
        "/customers",
        "/expenses",
        "/dashboard",
        "/reports/production",
        "/reports/sales",
        "/reports/inventory",
        "/reports/expenses",
        "/reports/profit",
        "/users",
        "/audit",
        "/settings"})
    public Object read(HttpServletRequest req,@PathVariable(required=false) Long id,@RequestParam Map<String,String> filters){
        return queries.read(pattern(req),id,filters);
    }
    private String pattern(HttpServletRequest req){
        return req.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE).toString().substring(5).replace("/{id}","");
    }

    @PostMapping({"/products",
        "/categories",
        "/production",
        "/production/{id}/entries",
        "/inventory/opening-stock",
        "/inventory/adjustments",
        "/sales",
        "/sales/{id}/confirm",
        "/sales/{id}/cancel",
        "/sales/{id}/payments",
        "/returns",
        "/damages",
        "/customers",
        "/expenses",
        "/users",
        "/users/{id}/reset",
        "/expenses/{id}/void",
        "/account/password",
        "/settings"})
    public ResponseEntity<?> post(HttpServletRequest req,@PathVariable(required=false) Long id,@Valid @RequestBody Command command){
        return write(pattern(req),id,command);
    }

    @PatchMapping({"/products/{id}/status",
        "/production/{id}/start",
        "/production/{id}/cancel",
        "/returns/{id}/approve",
        "/returns/{id}/reject",
        "/users/{id}/status"})
    public ResponseEntity<?> patch(HttpServletRequest req,@PathVariable(required=false) Long id,@Valid @RequestBody Command command){
        return write(pattern(req),id,command);
    }

    @PutMapping({"/products/{id}",
        "/categories/{id}",
        "/customers/{id}"})
    public ResponseEntity<?> put(HttpServletRequest req,@PathVariable(required=false) Long id,@Valid @RequestBody Command command){
        return write(pattern(req)+"/edit",id,command);
    }
    private ResponseEntity<?> write(String path,Long id,Command command){
        if(id!=null&&id<=0)throw new IllegalArgumentException();
        long result=operations.execute(path,id==null?0:id,command);
        var data=Map.of("id",result);
        if(Set.of("sales","products","production").contains(path))
            return ResponseEntity.created(java.net.URI.create("/api/"+path+"/"+result)).body(data);
        return ResponseEntity.status(!path.contains("/")&&!path.equals("settings")?201:200).body(data);
    }
}

package com.business.inventory.config;

import com.business.inventory.repository.Accounts;
import com.business.inventory.security.Actor;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    @Bean Clock clock(@Value("${app.business.zone}") String zone){return Clock.system(ZoneId.of(zone));}
    @Bean BCryptPasswordEncoder passwords(){return new BCryptPasswordEncoder(12);}
    @Bean UserDetailsService users(Accounts accounts){
        return name->accounts.findByUsername(normalize(name)).map(Actor::new).orElseThrow(()->new UsernameNotFoundException("Invalid credentials"));
    }
    public static String normalize(String s){return s.strip().toLowerCase(Locale.ROOT);}
    public static void validate(String name,String password){
        if(name==null||!name.matches("[a-z0-9._-]{3,50}")||password==null||password.length()<12||
            password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72||
            !password.matches("(?s)(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).+"))
            throw new IllegalArgumentException("Use a valid username and 12–72 byte password with upper, lower and digit.");
    }
    @Bean ApplicationRunner bootstrap(JdbcTemplate db, BCryptPasswordEncoder encoder,
            @Value("${BOOTSTRAP_USERNAME:}") String username,@Value("${BOOTSTRAP_PASSWORD:}") String password){
        return args->{
            if(db.queryForObject("select count(*) from users where role='ADMIN'",Long.class)>0)return;
            String name=normalize(username);
            if(name.isEmpty())throw new IllegalStateException("Set BOOTSTRAP_USERNAME and BOOTSTRAP_PASSWORD for first launch");
            validate(name,password);
            db.update("insert into users(username,password_hash,display_name,role) values(?,?,?,'ADMIN')",name,encoder.encode(password),name);
        };
    }
    private final Map<String,Deque<Long>> failures=new LinkedHashMap<>();
    private synchronized boolean limited(String key,boolean failed){
        long now=System.currentTimeMillis();
        if(failures.size()>=4096&&!failures.containsKey(key)) failures.remove(failures.keySet().iterator().next());
        var times=failures.computeIfAbsent(key,k->new ArrayDeque<>());
        while(!times.isEmpty()&&times.peek()<now-60000)times.remove();
        if(failed&&times.size()<8)times.add(now);
        return times.size()>=8;
    }
    private static void error(HttpServletRequest req,HttpServletResponse res,int status)throws IOException{
        res.setStatus(status);
        res.setContentType("application/json");
        res.getWriter().write(new tools.jackson.databind.ObjectMapper().writeValueAsString(Map.of(
            "status",status,"code","ACCESS_DENIED","message","Access denied","path",req.getRequestURI(),
            "correlationId",UUID.randomUUID().toString())));
    }
    @Bean SecurityFilterChain chain(HttpSecurity http,Accounts accounts)throws Exception{
        http.addFilterBefore(new OncePerRequestFilter(){
            protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
                var auth=SecurityContextHolder.getContext().getAuthentication();
                if(auth!=null&&auth.getPrincipal() instanceof Actor a&&
                    accounts.findByUsername(a.getUsername()).filter(u->u.enabled()&&u.revision()==a.revision).isEmpty()){
                    SecurityContextHolder.clearContext();
                    if(req.getSession(false)!=null)req.getSession().invalidate();
                }
                if(req.getRequestURI().equals("/login")&&req.getMethod().equals("POST")&&limited(req.getRemoteAddr(),false)){
                    res.sendRedirect("/login?error");return;
                }
                chain.doFilter(req,res);
            }
        },UsernamePasswordAuthenticationFilter.class);
        return http.authorizeHttpRequests(r->r.requestMatchers("/login","/api/csrf","/css/**","/error","/webjars/**").permitAll()
            .requestMatchers("/users/**","/expenses/**","/audit/**","/settings/**","/api/users/**","/api/expenses/**","/api/audit/**","/api/settings/**","/api/reports/profit","/api/reports/expenses","/products/add","/products/*/edit","/inventory/adjustments").hasRole("ADMIN")
            .anyRequest().authenticated())
            .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/dashboard",true)
                .failureHandler((q,s,e)->{limited(q.getRemoteAddr(),true);s.sendRedirect("/login?error");}))
            .logout(l->l.logoutSuccessUrl("/login"))
            .exceptionHandling(e->e.authenticationEntryPoint((q,s,x)->{
                if(q.getRequestURI().startsWith("/api/"))error(q,s,401);else s.sendRedirect("/login");
            }).accessDeniedHandler((q,s,x)->{
                if(q.getRequestURI().startsWith("/api/"))error(q,s,403);else s.sendError(403);
            })).build();
    }
}

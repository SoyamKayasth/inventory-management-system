package com.business.inventory.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;

public class Actor extends User {
    public final long revision;
    public Actor(com.business.inventory.entity.User u){
        super(u.username(),u.hash(),u.enabled(),true,true,true,List.of(new SimpleGrantedAuthority("ROLE_"+u.role())));
        revision=u.revision();
    }
    public static String name(){return SecurityContextHolder.getContext().getAuthentication().getName();}
    public static boolean admin(){return SecurityContextHolder.getContext().getAuthentication().getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));}
    public static void restrict(){if(!admin()) throw new AccessDeniedException("Administrator required");}
}

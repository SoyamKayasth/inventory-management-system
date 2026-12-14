package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="users")
public class User {
    @Id private Long id;
    @Column(name="username")
    private String username;
    @Column(name="password_hash")
    private String passwordHash;
    @Column(name="display_name")
    private String displayName;
    @Enumerated(EnumType.STRING)
    @Column(name="role")
    private Role role;
    @Column(name="active")
    private Boolean active;
    @Column(name="revision")
    private Long revision;
    @Column(name="created_at")
    private Instant createdAt;
    @Column(name="updated_at")
    private Instant updatedAt;
    public String username(){return username;}
    public String hash(){return passwordHash;}
    public Role role(){return role;}
    public boolean enabled(){return active;}
    public long revision(){return revision;}
}

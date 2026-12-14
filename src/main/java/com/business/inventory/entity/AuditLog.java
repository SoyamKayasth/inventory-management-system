package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="audit_logs")
public class AuditLog {
    @Id private Long id;
    @Column(name="actor_id")
    private Long actorId;
    @Column(name="action")
    private String action;
    @Column(name="entity_type")
    private String entityType;
    @Column(name="entity_id")
    private Long entityId;
    @Column(name="details")
    private String details;
    @Column(name="created_at")
    private Instant createdAt;

}

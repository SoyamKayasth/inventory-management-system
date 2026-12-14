package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="operation_requests")
public class OperationRequest {
    @Id private Long id;
    @Column(name="request_id")
    private UUID requestId;
    @Column(name="actor_id")
    private Long actorId;
    @Column(name="fingerprint")
    private String fingerprint;
    @Column(name="result_id")
    private Long resultId;
    @Column(name="created_at")
    private Instant createdAt;

}

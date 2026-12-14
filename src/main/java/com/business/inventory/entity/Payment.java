package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="payments")
public class Payment {
    @Id private Long id;
    @Column(name="sale_id")
    private Long saleId;
    @Column(name="request_id")
    private UUID requestId;
    @Column(name="amount", precision=14, scale=2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(name="method")
    private PaymentMethod method;
    @Column(name="kind")
    private String kind;
    @Column(name="reference")
    private String reference;
    @Column(name="recorded_by")
    private Long recordedBy;
    @Column(name="recorded_at")
    private Instant recordedAt;

}

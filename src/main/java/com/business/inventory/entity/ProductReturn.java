package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="product_returns")
public class ProductReturn {
    @Id private Long id;
    @Column(name="sale_id")
    private Long saleId;
    @Column(name="request_id")
    private UUID requestId;
    @Enumerated(EnumType.STRING)
    @Column(name="return_status")
    private ReturnStatus returnStatus;
    @Column(name="reason")
    private String reason;
    @Column(name="refund_amount", precision=14, scale=2)
    private BigDecimal refundAmount;
    @Column(name="requested_by")
    private Long requestedBy;
    @Column(name="approved_by")
    private Long approvedBy;
    @Column(name="created_at")
    private Instant createdAt;
    @Column(name="approved_at")
    private Instant approvedAt;

}

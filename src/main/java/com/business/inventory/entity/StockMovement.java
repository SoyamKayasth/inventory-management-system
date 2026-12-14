package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="stock_movements")
public class StockMovement {
    @Id private Long id;
    @Column(name="product_id")
    private Long productId;
    @Enumerated(EnumType.STRING)
    @Column(name="movement_type")
    private StockMovementType movementType;
    @Column(name="quantity")
    private Integer quantity;
    @Column(name="stock_before")
    private Integer stockBefore;
    @Column(name="stock_after")
    private Integer stockAfter;
    @Column(name="reference_type")
    private String referenceType;
    @Column(name="reference_id")
    private Long referenceId;
    @Column(name="remarks")
    private String remarks;
    @Column(name="performed_by")
    private Long performedBy;
    @Column(name="created_at")
    private Instant createdAt;

}

package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="damage_records")
public class DamageRecord {
    @Id private Long id;
    @Column(name="product_id")
    private Long productId;
    @Column(name="quantity")
    private Integer quantity;
    @Column(name="source")
    private String source;
    @Column(name="return_item_id")
    private Long returnItemId;
    @Column(name="reason")
    private String reason;
    @Column(name="recorded_by")
    private Long recordedBy;
    @Column(name="recorded_at")
    private Instant recordedAt;
    @Column(name="request_id")
    private UUID requestId;

}

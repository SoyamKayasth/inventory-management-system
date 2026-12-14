package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="production_entries")
public class ProductionEntry {
    @Id private Long id;
    @Column(name="batch_id")
    private Long batchId;
    @Column(name="request_id")
    private UUID requestId;
    @Column(name="accepted_quantity")
    private Integer acceptedQuantity;
    @Column(name="rejected_quantity")
    private Integer rejectedQuantity;
    @Column(name="recorded_by")
    private Long recordedBy;
    @Column(name="recorded_at")
    private Instant recordedAt;

}

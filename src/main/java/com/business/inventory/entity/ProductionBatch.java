package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="production_batches")
public class ProductionBatch {
    @Id private Long id;
    @Column(name="batch_number")
    private String batchNumber;
    @Column(name="product_id")
    private Long productId;
    @Column(name="planned_quantity")
    private Integer plannedQuantity;
    @Column(name="completed_quantity")
    private Integer completedQuantity;
    @Column(name="rejected_quantity")
    private Integer rejectedQuantity;
    @Column(name="cancelled_quantity")
    private Integer cancelledQuantity;
    @Enumerated(EnumType.STRING)
    @Column(name="production_status")
    private ProductionStatus productionStatus;
    @Column(name="scheduled_date")
    private LocalDate scheduledDate;
    @Column(name="start_date")
    private LocalDate startDate;
    @Column(name="completion_date")
    private LocalDate completionDate;
    @Column(name="total_cost", precision=14, scale=2)
    private BigDecimal totalCost;
    @Column(name="reason")
    private String reason;
    @Column(name="created_by")
    private Long createdBy;
    @Column(name="created_at")
    private Instant createdAt;
    @Column(name="updated_at")
    private Instant updatedAt;

}

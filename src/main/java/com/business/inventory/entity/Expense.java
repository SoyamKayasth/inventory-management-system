package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="expenses")
public class Expense {
    @Id private Long id;
    @Column(name="category")
    private String category;
    @Column(name="amount", precision=14, scale=2)
    private BigDecimal amount;
    @Column(name="expense_date")
    private LocalDate expenseDate;
    @Column(name="description")
    private String description;
    @Column(name="production_batch_id")
    private Long productionBatchId;
    @Column(name="cost_treatment")
    private String costTreatment;
    @Column(name="created_by")
    private Long createdBy;
    @Column(name="created_at")
    private Instant createdAt;

}

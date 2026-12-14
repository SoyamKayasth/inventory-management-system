package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="return_items")
public class ReturnItem {
    @Id private Long id;
    @Column(name="return_id")
    private Long returnId;
    @Column(name="sale_item_id")
    private Long saleItemId;
    @Column(name="quantity")
    private Integer quantity;
    @Enumerated(EnumType.STRING)
    @Column(name="condition")
    private ReturnCondition condition;
    @Column(name="allocated_refund", precision=14, scale=2)
    private BigDecimal allocatedRefund;

}

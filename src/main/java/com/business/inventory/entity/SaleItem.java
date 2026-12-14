package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="sale_items")
public class SaleItem {
    @Id private Long id;
    @Column(name="sale_id")
    private Long saleId;
    @Column(name="product_id")
    private Long productId;
    @Column(name="quantity")
    private Integer quantity;
    @Column(name="unit_price", precision=14, scale=2)
    private BigDecimal unitPrice;
    @Column(name="unit_cost", precision=14, scale=2)
    private BigDecimal unitCost;
    @Column(name="subtotal", precision=14, scale=2)
    private BigDecimal subtotal;
    @Column(name="allocated_discount", precision=14, scale=2)
    private BigDecimal allocatedDiscount;

}

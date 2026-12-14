package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="products")
public class Product {
    @Id private Long id;
    @Column(name="sku")
    private String sku;
    @Column(name="name")
    private String name;
    @Column(name="category_id")
    private Long categoryId;
    @Column(name="description")
    private String description;
    @Column(name="unit")
    private String unit;
    @Column(name="manufacturing_cost", precision=14, scale=2)
    private BigDecimal manufacturingCost;
    @Column(name="selling_price", precision=14, scale=2)
    private BigDecimal sellingPrice;
    @Column(name="minimum_stock")
    private Integer minimumStock;
    @Column(name="active")
    private Boolean active;
    @Column(name="created_at")
    private Instant createdAt;
    @Column(name="updated_at")
    private Instant updatedAt;

}

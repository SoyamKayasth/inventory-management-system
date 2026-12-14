package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="inventory")
public class Inventory {
    @Id private Long id;
    @Column(name="product_id")
    private Long productId;
    @Column(name="available_quantity")
    private Integer availableQuantity;
    @Column(name="version")
    private Long version;
    @Column(name="last_updated")
    private Instant lastUpdated;

}

package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="sales")
public class Sale {
    @Id private Long id;
    @Column(name="invoice_number")
    private String invoiceNumber;
    @Column(name="request_id")
    private UUID requestId;
    @Column(name="customer_id")
    private Long customerId;
    @Column(name="subtotal", precision=14, scale=2)
    private BigDecimal subtotal;
    @Column(name="discount", precision=14, scale=2)
    private BigDecimal discount;
    @Column(name="tax_amount", precision=14, scale=2)
    private BigDecimal taxAmount;
    @Column(name="total_amount", precision=14, scale=2)
    private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING)
    @Column(name="sale_status")
    private SaleStatus saleStatus;
    @Enumerated(EnumType.STRING)
    @Column(name="payment_status")
    private PaymentStatus paymentStatus;
    @Column(name="sold_by")
    private Long soldBy;
    @Column(name="sale_date")
    private Instant saleDate;
    @Column(name="cancelled_at")
    private Instant cancelledAt;
    @Column(name="reason")
    private String reason;
    @Column(name="created_at")
    private Instant createdAt;
    @Column(name="updated_at")
    private Instant updatedAt;

}

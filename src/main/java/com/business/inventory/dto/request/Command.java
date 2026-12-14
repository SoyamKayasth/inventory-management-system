package com.business.inventory.dto.request;

import java.util.*;
import java.math.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record Command(@NotNull UUID requestId, @Size(max=150) String name,@Size(max=50) String sku,
    @Positive Long categoryId,@Size(max=2000) String description,@Size(max=30) String unit,
    @PositiveOrZero @Digits(integer=12,fraction=2) BigDecimal manufacturingCost,
    @PositiveOrZero @Digits(integer=12,fraction=2) BigDecimal sellingPrice,
    @PositiveOrZero Integer minimumStock,Boolean active,@Positive Long productId,
    @Positive Integer quantity,String direction,@Size(max=500) String reason,
    @Positive Integer plannedQuantity,Boolean start,java.time.LocalDate scheduledDate,
    @PositiveOrZero @Digits(integer=12,fraction=2) BigDecimal totalCost,
    @PositiveOrZero Integer acceptedQuantity,@PositiveOrZero Integer rejectedQuantity,
    @Positive Long customerId,@PositiveOrZero @Digits(integer=12,fraction=2) BigDecimal discount,
    @Size(min=1,max=100) List<@NotNull @Valid Line> items,
    @Positive @Digits(integer=12,fraction=2) BigDecimal amount,String method,String kind,
    @Positive Long saleId,@Positive Long saleItemId,String condition,
    @Size(max=30) String phone,@Email @Size(max=150) String email,@Size(max=500) String address,
    @Size(max=100) String category,java.time.LocalDate expenseDate,@Positive Long productionBatchId,String costTreatment,
    String username,String password,String currentPassword) {
    public record Line(@NotNull @Positive Long productId,@NotNull @Positive Integer quantity){}
    public static <T> T need(T value){
        if(value==null||value instanceof String s&&s.isBlank())throw new IllegalArgumentException("Missing required field");
        return value;
    }
    public boolean enabled(){return !Boolean.FALSE.equals(active);}
    public String toString(){return "Command["+requestId+"]";}
}

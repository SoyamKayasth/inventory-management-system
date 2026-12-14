package com.business.inventory.service;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class AllocationTest {
    @Test void cumulativeRoundingAssignsEveryPaisa(){
        BigDecimal credit=new BigDecimal("1.00");
        var first=SalesService.share(credit,BigDecimal.ONE,BigDecimal.valueOf(3));
        var second=SalesService.share(credit,BigDecimal.valueOf(2),BigDecimal.valueOf(3));
        assertEquals(new BigDecimal("0.33"),first);
        assertEquals(new BigDecimal("0.34"),second.subtract(first));
        assertEquals(new BigDecimal("0.33"),credit.subtract(second));
    }
}

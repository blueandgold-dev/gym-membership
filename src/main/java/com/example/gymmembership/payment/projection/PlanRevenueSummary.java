package com.example.gymmembership.payment.projection;

import java.math.BigDecimal;

public record PlanRevenueSummary(
        Long planId,
        String planName,
        long paymentCount,
        BigDecimal totalRevenue
) {
}

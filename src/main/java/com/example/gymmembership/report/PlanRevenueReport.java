package com.example.gymmembership.report;

import java.math.BigDecimal;

public record PlanRevenueReport(
        Long planId,
        String planName,
        Long membershipCount,
        BigDecimal totalRevenue
) {
}

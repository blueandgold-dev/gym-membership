package com.example.gymmembership.report;

import java.math.BigDecimal;

public record RankedPlanRevenueReport(
        Long planId,
        String planName,
        Long membershipCount,
        BigDecimal totalRevenue,
        Integer planRank
) {
}

package com.example.gymmembership.architecture.procedure;

import java.math.BigDecimal;

public record MembershipRevenueRow(
        String planName,
        Long activeCount,
        BigDecimal totalPaid
) {
}

package com.example.gymmembership.dashboard.dto;

import java.math.BigDecimal;

public record DashboardSummary(
        long totalMembers,
        long activeMemberships,
        BigDecimal completedRevenue
) {
}

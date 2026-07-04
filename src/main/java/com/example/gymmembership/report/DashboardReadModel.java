package com.example.gymmembership.report;

import java.math.BigDecimal;

public record DashboardReadModel(
        long totalMembers,
        long activeMemberships,
        long expiringSoon,
        BigDecimal completedRevenue
) {
}

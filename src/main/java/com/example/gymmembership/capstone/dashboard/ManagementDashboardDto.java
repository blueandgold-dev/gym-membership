package com.example.gymmembership.capstone.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record ManagementDashboardDto(
        long activeMemberCount,
        List<ExpiringMembershipRow> expiringMemberships,
        BigDecimal totalRevenue,
        List<PlanRevenueRow> topPlans
) {
}

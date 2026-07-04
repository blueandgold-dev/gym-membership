package com.example.gymmembership.dashboard;

public record DashboardMetrics(
        long totalMembers,
        long activeMembers,
        long activeMemberships,
        long pendingMemberships,
        long completedPayments
) {
}

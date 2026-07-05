package com.example.gymmembership.capstone.dashboard;

import java.math.BigDecimal;

public record PlanRevenueRow(
        Long planId,
        String planName,
        long activeMembershipCount,
        BigDecimal revenue
) {
}

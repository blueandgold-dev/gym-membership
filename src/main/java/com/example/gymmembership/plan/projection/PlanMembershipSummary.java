package com.example.gymmembership.plan.projection;

public record PlanMembershipSummary(
        Long planId,
        String planName,
        long total
) {
}

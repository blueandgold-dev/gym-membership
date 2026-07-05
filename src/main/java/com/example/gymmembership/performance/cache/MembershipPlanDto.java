package com.example.gymmembership.performance.cache;

import com.example.gymmembership.plan.MembershipPlan;

import java.math.BigDecimal;

public record MembershipPlanDto(
        Long id,
        String name,
        int durationMonths,
        BigDecimal priceAmount,
        String currency
) {
    public static MembershipPlanDto from(MembershipPlan plan) {
        return new MembershipPlanDto(
                plan.getId(),
                plan.getName(),
                plan.getDurationMonths(),
                plan.getPrice().getAmount(),
                plan.getPrice().getCurrency().getCurrencyCode()
        );
    }
}

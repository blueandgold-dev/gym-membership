package com.example.gymmembership.performance;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipRow(
        Long id,
        String memberName,
        String planName,
        MembershipStatus status,
        LocalDate startDate,
        LocalDate endDate
) {
}

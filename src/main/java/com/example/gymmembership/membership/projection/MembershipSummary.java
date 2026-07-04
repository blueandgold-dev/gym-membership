package com.example.gymmembership.membership.projection;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipSummary(
        Long membershipId,
        String memberName,
        String planName,
        LocalDate startDate,
        LocalDate endDate,
        MembershipStatus status
) {
}

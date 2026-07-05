package com.example.gymmembership.concurrency;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipConflictView(
        Long membershipId,
        MembershipStatus status,
        LocalDate startDate,
        LocalDate endDate,
        Long version
) {
}

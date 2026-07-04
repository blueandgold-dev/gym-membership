package com.example.gymmembership.membership.search;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipSearchResult(
        Long id,
        String memberName,
        String planName,
        LocalDate startDate,
        LocalDate endDate,
        MembershipStatus status
) {
}

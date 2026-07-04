package com.example.gymmembership.membership.search;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipSearchCriteria(
        Long memberId,
        Long planId,
        MembershipStatus status,
        LocalDate startFrom,
        LocalDate startTo
) {
}

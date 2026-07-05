package com.example.gymmembership.capstone.membership;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record CapstoneMembershipSearchCriteria(
        Long memberId,
        Long planId,
        MembershipStatus status,
        LocalDate startDateFrom,
        LocalDate startDateTo
) {
}

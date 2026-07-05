package com.example.gymmembership.capstone.membership;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record CapstoneMembershipRow(
        Long membershipId,
        Long memberId,
        String memberName,
        Long planId,
        String planName,
        MembershipStatus status,
        LocalDate startDate,
        LocalDate endDate
) {
}

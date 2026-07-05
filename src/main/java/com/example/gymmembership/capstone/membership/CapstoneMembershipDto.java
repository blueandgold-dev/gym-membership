package com.example.gymmembership.capstone.membership;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record CapstoneMembershipDto(
        Long id,
        Long memberId,
        Long planId,
        MembershipStatus status,
        LocalDate startDate,
        LocalDate endDate,
        Long version
) {
    public static CapstoneMembershipDto from(Membership membership) {
        return new CapstoneMembershipDto(
                membership.getId(),
                membership.getMemberId(),
                membership.getPlanId(),
                membership.getStatus(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getVersion()
        );
    }
}

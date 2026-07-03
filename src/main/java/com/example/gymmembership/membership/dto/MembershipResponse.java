package com.example.gymmembership.membership.dto;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipResponse(
        Long id,
        LocalDate startDate,
        LocalDate endDate,
        MembershipStatus status
) {
    public static MembershipResponse from(Membership membership) {
        return new MembershipResponse(
                membership.getId(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus()
        );
    }
}

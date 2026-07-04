package com.example.gymmembership.membership.dto;

import com.example.gymmembership.membership.MembershipStatus;
import java.time.LocalDate;

public record MembershipResponse(
        Long id,
        Long memberId,
        Long planId,
        LocalDate startDate,
        LocalDate endDate,
        MembershipStatus status
) {
}

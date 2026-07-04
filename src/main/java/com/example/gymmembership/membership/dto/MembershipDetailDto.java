package com.example.gymmembership.membership.dto;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipDetailDto(
        Long id,
        String memberName,
        String planName,
        LocalDate startDate,
        LocalDate endDate,
        MembershipStatus status
) {
}

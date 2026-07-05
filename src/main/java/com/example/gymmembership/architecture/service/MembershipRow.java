package com.example.gymmembership.architecture.service;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipRow(
        Long membershipId,
        String memberName,
        String planName,
        MembershipStatus status,
        LocalDate startDate,
        LocalDate endDate
) {
}

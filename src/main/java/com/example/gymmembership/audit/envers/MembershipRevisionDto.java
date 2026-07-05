package com.example.gymmembership.audit.envers;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public record MembershipRevisionDto(
        Number revision,
        MembershipStatus status,
        LocalDate startDate,
        LocalDate endDate
) {
}

package com.example.gymmembership.report;

import com.example.gymmembership.membership.MembershipStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipReportRow(
        Long membershipId,
        String memberName,
        String planName,
        LocalDate startDate,
        LocalDate endDate,
        MembershipStatus status,
        BigDecimal totalPaid
) {
}

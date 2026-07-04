package com.example.gymmembership.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipPaymentSummary(
        Long membershipId,
        LocalDate startDate,
        LocalDate endDate,
        long paymentCount,
        BigDecimal totalPaid
) {
}

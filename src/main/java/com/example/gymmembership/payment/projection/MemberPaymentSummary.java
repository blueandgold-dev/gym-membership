package com.example.gymmembership.payment.projection;

import java.math.BigDecimal;

public record MemberPaymentSummary(
        Long memberId,
        String memberName,
        long paymentCount,
        BigDecimal totalPaid
) {
}

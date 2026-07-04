package com.example.gymmembership.payment.projection;

import java.math.BigDecimal;

public record PaymentSummary(
        long paymentCount,
        BigDecimal totalAmount,
        BigDecimal averageAmount
) {
}

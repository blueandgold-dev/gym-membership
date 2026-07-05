package com.example.gymmembership.payment.idempotency;

import java.math.BigDecimal;

public record PaymentReceipt(
        Long paymentId,
        Long membershipId,
        BigDecimal amount,
        String currency
) {
}

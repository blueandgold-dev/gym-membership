package com.example.gymmembership.capstone.payment;

import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record CapstonePaymentDto(
        Long id,
        Long membershipId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        Instant paidAt,
        String idempotencyKey
) {
    public static CapstonePaymentDto from(Payment payment) {
        return new CapstonePaymentDto(
                payment.getId(),
                payment.getMembership().getId(),
                payment.getAmount().getAmount(),
                payment.getAmount().getCurrency().getCurrencyCode(),
                payment.getStatus(),
                payment.getPaidAt(),
                payment.getIdempotencyKey()
        );
    }
}

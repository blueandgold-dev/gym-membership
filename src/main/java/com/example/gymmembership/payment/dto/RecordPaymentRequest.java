package com.example.gymmembership.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record RecordPaymentRequest(
        @NotNull Long membershipId,
        @NotNull @DecimalMin("0.00") BigDecimal amount,
        @NotBlank String currency
) {
}

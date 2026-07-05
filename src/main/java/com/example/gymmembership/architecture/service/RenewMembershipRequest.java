package com.example.gymmembership.architecture.service;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RenewMembershipRequest(
        @NotNull @Positive BigDecimal amount,
        @NotNull String currency
) {
}

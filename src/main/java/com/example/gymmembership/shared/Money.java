package com.example.gymmembership.shared;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

@Embeddable
public class Money {

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    protected Money() {
    }

    public Money(BigDecimal amount, Currency currency) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("Amount must be zero or greater");
        }
        this.amount = amount;
        this.currency = Objects.requireNonNull(currency, "Currency is required").getCurrencyCode();
    }

    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return Currency.getInstance(currency); }
}

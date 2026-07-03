package com.example.gymmembership.shared;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void createsValidMoney() {
        Money money = new Money(new BigDecimal("12000.00"), Currency.getInstance("PHP"));
        assertThat(money.getAmount()).isEqualByComparingTo("12000.00");
        assertThat(money.getCurrency().getCurrencyCode()).isEqualTo("PHP");
    }

    @Test
    void rejectsNegativeAmount() {
        assertThatThrownBy(() -> new Money(new BigDecimal("-1.00"), Currency.getInstance("PHP")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

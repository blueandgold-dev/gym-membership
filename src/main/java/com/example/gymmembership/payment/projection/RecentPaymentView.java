package com.example.gymmembership.payment.projection;

import com.example.gymmembership.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public interface RecentPaymentView {

    Long getId();

    BigDecimal getAmountAmount();

    String getAmountCurrency();

    Instant getPaidAt();

    PaymentStatus getStatus();
}

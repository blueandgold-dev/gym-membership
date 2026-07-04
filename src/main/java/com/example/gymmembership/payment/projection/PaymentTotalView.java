package com.example.gymmembership.payment.projection;

import java.math.BigDecimal;

public interface PaymentTotalView {

    Long getPaymentCount();

    BigDecimal getTotalAmount();
}

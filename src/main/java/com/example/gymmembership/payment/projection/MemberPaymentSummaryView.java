package com.example.gymmembership.payment.projection;

import java.math.BigDecimal;

public interface MemberPaymentSummaryView {

    Long getMemberId();

    String getMemberName();

    Long getPaymentCount();

    BigDecimal getTotalPaid();
}

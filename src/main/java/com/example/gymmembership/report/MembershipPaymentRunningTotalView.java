package com.example.gymmembership.report;

import java.math.BigDecimal;
import java.time.Instant;

public interface MembershipPaymentRunningTotalView {
    Long getPaymentId();
    Long getMembershipId();
    BigDecimal getAmount();
    Instant getPaidAt();
    BigDecimal getRunningTotal();
}

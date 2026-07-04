package com.example.gymmembership.payment.projection;

import java.math.BigDecimal;

public interface DashboardPaymentSummary {

    Long getCompletedCount();

    BigDecimal getCompletedTotal();

    BigDecimal getAverageAmount();
}

package com.example.gymmembership.payment.projection;

import java.math.BigDecimal;

public interface PlanRevenueSummaryView {

    Long getPlanId();

    String getPlanName();

    Long getMembershipCount();

    BigDecimal getTotalRevenue();
}

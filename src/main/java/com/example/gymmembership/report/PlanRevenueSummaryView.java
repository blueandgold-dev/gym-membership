package com.example.gymmembership.report;

import java.math.BigDecimal;

public interface PlanRevenueSummaryView {
    Long getPlanId();
    String getPlanName();
    BigDecimal getTotalRevenue();
}

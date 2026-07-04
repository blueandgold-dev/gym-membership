package com.example.gymmembership.report;

public interface PlanMembershipSummaryView {
    Long getPlanId();
    String getPlanName();
    Long getActiveCount();
}

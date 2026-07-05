package com.example.gymmembership.architecture.readmodel;

import com.example.gymmembership.membership.MembershipStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface MembershipRevenueViewRow {

    Long getMembershipId();

    String getMemberName();

    String getPlanName();

    MembershipStatus getStatus();

    LocalDate getStartDate();

    LocalDate getEndDate();

    BigDecimal getTotalPaid();
}

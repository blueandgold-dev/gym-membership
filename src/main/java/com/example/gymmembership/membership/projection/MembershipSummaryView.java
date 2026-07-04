package com.example.gymmembership.membership.projection;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.LocalDate;

public interface MembershipSummaryView {

    Long getId();

    LocalDate getStartDate();

    LocalDate getEndDate();

    MembershipStatus getStatus();
}

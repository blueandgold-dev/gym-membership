package com.example.gymmembership.membership.projection;

import com.example.gymmembership.member.projection.MemberNameView;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.plan.projection.PlanNameView;

import java.time.LocalDate;

public interface MembershipDetailView {

    Long getId();

    LocalDate getStartDate();

    LocalDate getEndDate();

    MembershipStatus getStatus();

    MemberNameView getMember();

    PlanNameView getPlan();
}

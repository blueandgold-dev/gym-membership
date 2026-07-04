package com.example.gymmembership.membership.projection;

import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDate;

public interface MembershipDisplayView {

    Long getId();

    LocalDate getStartDate();

    LocalDate getEndDate();

    MembershipStatus getStatus();

    @Value("#{target.member.firstName + ' ' + target.member.lastName}")
    String getMemberName();

    @Value("#{target.plan.name}")
    String getPlanName();
}

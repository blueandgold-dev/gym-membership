package com.example.gymmembership.membership.projection;

import com.example.gymmembership.membership.MembershipStatus;

public record MembershipStatusSummary(
        MembershipStatus status,
        long total
) {
}

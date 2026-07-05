package com.example.gymmembership.membership.history;

import com.example.gymmembership.membership.MembershipStatus;

import java.time.Instant;

public record MembershipStatusHistoryRow(
        MembershipStatus oldStatus,
        MembershipStatus newStatus,
        String reason,
        Instant changedAt,
        String changedBy
) {
}

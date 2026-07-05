package com.example.gymmembership.capstone.event;

import java.time.Instant;

public record MembershipSuspendedEvent(
        Long membershipId,
        Long memberId,
        String reason,
        Instant occurredAt
) {
}

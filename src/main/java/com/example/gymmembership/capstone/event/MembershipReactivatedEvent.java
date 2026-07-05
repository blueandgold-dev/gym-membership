package com.example.gymmembership.capstone.event;

import java.time.Instant;

public record MembershipReactivatedEvent(
        Long membershipId,
        Long memberId,
        Instant occurredAt
) {
}

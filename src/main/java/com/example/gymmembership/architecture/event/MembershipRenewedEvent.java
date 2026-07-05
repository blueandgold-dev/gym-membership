package com.example.gymmembership.architecture.event;

import java.time.Instant;
import java.time.LocalDate;

public record MembershipRenewedEvent(
        Long membershipId,
        Long memberId,
        LocalDate newEndDate,
        Instant occurredAt
) {
}

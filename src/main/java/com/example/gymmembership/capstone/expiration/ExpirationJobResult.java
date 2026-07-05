package com.example.gymmembership.capstone.expiration;

import java.time.Instant;

public record ExpirationJobResult(
        int expiredCount,
        int skippedCount,
        Instant completedAt
) {
}

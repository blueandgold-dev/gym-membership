package com.example.gymmembership.capstone.expiration;

public record ExpirationBatchResult(
        int expiredCount,
        int skippedCount
) {
}

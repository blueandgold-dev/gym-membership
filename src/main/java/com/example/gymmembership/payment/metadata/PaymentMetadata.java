package com.example.gymmembership.payment.metadata;

public record PaymentMetadata(
        String provider,
        String channel,
        GatewayMetadata gateway
) {
}

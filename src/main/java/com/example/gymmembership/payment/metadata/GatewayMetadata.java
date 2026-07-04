package com.example.gymmembership.payment.metadata;

public record GatewayMetadata(
        String referenceNumber,
        String statusCode
) {
}

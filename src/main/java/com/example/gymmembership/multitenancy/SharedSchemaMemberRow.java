package com.example.gymmembership.multitenancy;

public record SharedSchemaMemberRow(
        Long id,
        String fullName,
        String email
) {
}

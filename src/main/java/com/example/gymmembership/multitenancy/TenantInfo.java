package com.example.gymmembership.multitenancy;

public record TenantInfo(
        Long tenantId,
        String tenantKey,
        String schemaName,
        String jdbcUrl,
        String databaseUsername,
        String databasePassword,
        boolean active
) {
}

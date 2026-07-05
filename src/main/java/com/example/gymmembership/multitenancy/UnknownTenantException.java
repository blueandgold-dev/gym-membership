package com.example.gymmembership.multitenancy;

public class UnknownTenantException extends RuntimeException {

    public UnknownTenantException(String tenantKey) {
        super("Unknown tenant: " + tenantKey);
    }
}

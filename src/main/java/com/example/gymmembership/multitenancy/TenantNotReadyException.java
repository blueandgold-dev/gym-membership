package com.example.gymmembership.multitenancy;

public class TenantNotReadyException extends RuntimeException {

    public TenantNotReadyException(String tenantKey) {
        super("Tenant is not ready: " + tenantKey);
    }
}

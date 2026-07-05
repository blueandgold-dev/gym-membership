package com.example.gymmembership.multitenancy;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class TenantOwnedEntity {

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private Long tenantId;

    public Long getTenantId() {
        return tenantId;
    }

    protected void assignTenant(Long tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant is required");
        }
        this.tenantId = tenantId;
    }
}

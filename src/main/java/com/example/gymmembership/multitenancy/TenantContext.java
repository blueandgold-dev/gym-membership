package com.example.gymmembership.multitenancy;

public final class TenantContext {

    private static final ThreadLocal<TenantInfo> CURRENT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenant(TenantInfo tenant) {
        if (tenant == null) {
            throw new IllegalArgumentException("Tenant is required");
        }
        CURRENT.set(tenant);
    }

    public static TenantInfo getTenant() {
        TenantInfo tenant = CURRENT.get();
        if (tenant == null) {
            throw new IllegalStateException("No tenant selected");
        }
        return tenant;
    }

    public static Long getTenantId() {
        return getTenant().tenantId();
    }

    public static String getTenantKey() {
        return getTenant().tenantKey();
    }

    public static String getSchemaName() {
        return getTenant().schemaName();
    }

    public static void clear() {
        CURRENT.remove();
    }
}

package com.example.gymmembership.multitenancy;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TenantRegistry {

    private final Map<String, TenantInfo> tenants = new ConcurrentHashMap<>();

    public TenantRegistry() {
        register(new TenantInfo(
                1L,
                "gym-alpha",
                "gym_alpha",
                "jdbc:postgresql://localhost:5432/gym_alpha",
                "gym_app",
                "gym_password",
                true
        ));
        register(new TenantInfo(
                2L,
                "gym-beta",
                "gym_beta",
                "jdbc:postgresql://localhost:5432/gym_beta",
                "gym_app",
                "gym_password",
                true
        ));
    }

    public Optional<TenantInfo> findByKey(String tenantKey) {
        if (tenantKey == null || tenantKey.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(tenants.get(tenantKey.trim()));
    }

    public void register(TenantInfo tenant) {
        tenants.put(tenant.tenantKey(), tenant);
    }
}

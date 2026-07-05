package com.example.gymmembership.multitenancy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TenantContextTest {

    @AfterEach
    void clearTenant() {
        TenantContext.clear();
    }

    @Test
    void shouldReturnCurrentTenant() {
        TenantInfo tenant = new TenantInfo(
                1L,
                "gym-alpha",
                "gym_alpha",
                "jdbc:postgresql://localhost:5432/gym_alpha",
                "gym_app",
                "secret",
                true
        );

        TenantContext.setTenant(tenant);

        assertThat(TenantContext.getTenantId()).isEqualTo(1L);
        assertThat(TenantContext.getTenantKey()).isEqualTo("gym-alpha");
        assertThat(TenantContext.getSchemaName()).isEqualTo("gym_alpha");
    }

    @Test
    void shouldFailWhenTenantIsMissing() {
        assertThatThrownBy(TenantContext::getTenant)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No tenant selected");
    }
}

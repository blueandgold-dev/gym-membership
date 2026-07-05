package com.example.gymmembership.multitenancy;

import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HibernateSchemaTenantConfig {

    @Bean
    HibernatePropertiesCustomizer tenantHibernatePropertiesCustomizer(
            CurrentTenantResolver tenantResolver,
            SchemaTenantConnectionProvider connectionProvider
    ) {
        return properties -> {
            properties.put(
                    AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER,
                    connectionProvider
            );
            properties.put(
                    AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER,
                    tenantResolver
            );
        };
    }
}

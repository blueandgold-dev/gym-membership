package com.example.gymmembership.multitenancy;

import org.flywaydb.core.Flyway;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

@Service
public class TenantProvisioningService {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;
    private final TenantDataSourceRegistry dataSourceRegistry;
    private final TenantRegistry tenantRegistry;

    public TenantProvisioningService(
            JdbcTemplate jdbcTemplate,
            DataSource dataSource,
            TenantDataSourceRegistry dataSourceRegistry,
            TenantRegistry tenantRegistry
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
        this.dataSourceRegistry = dataSourceRegistry;
        this.tenantRegistry = tenantRegistry;
    }

    public void createSchemaTenant(TenantInfo tenant) {
        jdbcTemplate.execute("create schema if not exists " + quoteIdentifier(tenant.schemaName()));

        Flyway.configure()
                .dataSource(dataSource)
                .schemas(tenant.schemaName())
                .defaultSchema(tenant.schemaName())
                .locations("classpath:db/migration/tenant")
                .load()
                .migrate();

        tenantRegistry.register(tenant);
    }

    public void registerDatabaseTenant(TenantInfo tenant) {
        dataSourceRegistry.addTenantDataSource(tenant);
        tenantRegistry.register(tenant);
    }

    private String quoteIdentifier(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}

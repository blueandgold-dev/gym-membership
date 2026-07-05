package com.example.gymmembership.multitenancy;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TenantDataSourceRegistry {

    private final Map<Object, Object> dataSources = new ConcurrentHashMap<>();
    private final DataSource defaultDataSource;

    public TenantDataSourceRegistry(DataSource defaultDataSource) {
        this.defaultDataSource = defaultDataSource;
    }

    public Map<Object, Object> getDataSources() {
        return Map.copyOf(dataSources);
    }

    public DataSource getDefaultDataSource() {
        return defaultDataSource;
    }

    public void addTenantDataSource(TenantInfo tenant) {
        dataSources.put(tenant.tenantKey(), createTenantDataSource(tenant));
    }

    private DataSource createTenantDataSource(TenantInfo tenant) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(tenant.jdbcUrl());
        config.setUsername(tenant.databaseUsername());
        config.setPassword(tenant.databasePassword());
        config.setPoolName("tenant-" + tenant.tenantKey());
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(0);
        return new HikariDataSource(config);
    }
}

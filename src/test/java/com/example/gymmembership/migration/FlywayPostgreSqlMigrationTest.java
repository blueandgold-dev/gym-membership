package com.example.gymmembership.migration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("migration")
@Testcontainers
@SpringBootTest(properties = {
        "spring.flyway.enabled=true",
        "spring.flyway.locations=classpath:db/chapter-10/migration",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.jpa.properties.hibernate.cache.use_second_level_cache=false",
        "spring.jpa.properties.hibernate.cache.use_query_cache=false"
})
class FlywayPostgreSqlMigrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("gym_membership_migration_test")
            .withUsername("gym_app")
            .withPassword("gym_password");

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void shouldApplyFlywayMigrationsToEmptyPostgreSqlDatabase() {
        Integer applied = jdbcTemplate.queryForObject("""
                select count(*)
                  from flyway_schema_history
                 where success = true
                """, Integer.class);

        Integer memberTable = jdbcTemplate.queryForObject("""
                select count(*)
                  from information_schema.tables
                 where table_schema = 'public'
                   and table_name = 'member'
                """, Integer.class);

        Integer emailIndex = jdbcTemplate.queryForObject("""
                select count(*)
                  from pg_indexes
                 where schemaname = 'public'
                   and indexname = 'uk_member_email_lower'
                """, Integer.class);

        assertThat(applied).isEqualTo(2);
        assertThat(memberTable).isEqualTo(1);
        assertThat(emailIndex).isEqualTo(1);
    }
}

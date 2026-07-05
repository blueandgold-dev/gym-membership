# Chapter 10 — Testing the Persistence Layer

This branch adds PostgreSQL-focused persistence tests for the gym membership sample. The goal is not to retest Spring Data itself, but to verify mappings, queries, constraints, transactions, concurrency, and PostgreSQL-specific behavior.

## Testcontainers setup

The base persistence test starts PostgreSQL 17 with Testcontainers and connects the JPA test slice through dynamic datasource properties.

```java
@Testcontainers
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestAuditingConfig.class)
public abstract class PostgreSqlDataJpaTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("gym_membership_test")
            .withUsername("gym_app")
            .withPassword("gym_password");

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }
}
```

This removes H2 differences for PostgreSQL features such as sequences, JSONB operators, expression indexes, lock behavior, and native SQL.

## Fixtures

`PersistenceFixtures` creates valid members, plans, memberships, and payments. Tests customize only the values that matter.

```java
Member member = fixtures.persistMember("Ana", "Santos", "ana@example.com");
MembershipPlan plan = fixtures.persistPlan("Monthly", 1);
Membership membership = fixtures.persistMembership(
        member,
        plan,
        MembershipStatus.ACTIVE,
        LocalDate.of(2026, 7, 1),
        LocalDate.of(2026, 7, 31)
);
fixtures.flushAndClear();
```

`flushAndClear()` forces SQL execution and prevents tests from passing because of cached managed entities.

## Repository and mapping tests

The branch includes tests for:

- derived queries, including matching records, date boundaries, and sorting
- JPQL projections and aggregate results
- fetch behavior for detail queries
- Specifications with optional criteria and pagination
- pagination and stable ordering
- native PostgreSQL queries and JSONB behavior
- database constraints
- optimistic locking
- query-count regression checks
- Flyway migration execution against an empty PostgreSQL database

## Query-count guard

The query-count test uses Hibernate statistics to protect performance improvements.

```java
Statistics statistics = entityManagerFactory
        .unwrap(SessionFactory.class)
        .getStatistics();
statistics.clear();

Page<MembershipRow> page = membershipRepository.findRowsByStatusForPerformance(
        MembershipStatus.ACTIVE,
        PageRequest.of(0, 10)
);

assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(2);
assertThat(statistics.getEntityLoadCount()).isEqualTo(0);
```

This protects DTO projection queries from accidentally becoming entity-loading queries again.

## Flyway migration test

The migration test starts an empty PostgreSQL database, runs test migrations from `src/test/resources/db/chapter-10/migration`, and checks the schema history, table creation, and index creation.

```java
@SpringBootTest(properties = {
        "spring.flyway.enabled=true",
        "spring.flyway.locations=classpath:db/chapter-10/migration",
        "spring.jpa.hibernate.ddl-auto=none"
})
class FlywayPostgreSqlMigrationTest {
}
```

This confirms that migration scripts can build a fresh database without relying on Hibernate schema generation.

## Running the tests

With Maven and Docker available:

```bash
mvn test
```

To run only persistence-tagged tests:

```bash
mvn test -Dgroups=persistence
```

To run the migration test:

```bash
mvn test -Dtest=FlywayPostgreSqlMigrationTest
```

## Practical rule

Test the persistence behavior the application owns:

- custom queries
- mappings
- database constraints
- projections
- transaction boundaries
- concurrency rules
- PostgreSQL-specific SQL

Avoid spending effort on basic `JpaRepository` behavior that the framework already covers.

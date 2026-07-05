# Chapter 8 — Diagnosing and Improving Performance

This chapter adds concrete examples for inspecting SQL, removing unnecessary queries, and improving PostgreSQL access in the Gym Membership Management System.

## Added examples

- Lazy relationships remain the default for `Membership.member`, `Membership.plan`, and `Membership.payments`.
- `@EntityGraph` methods load `member` and `plan` only for use cases that need them.
- Named entity graphs define reusable fetch plans:
  - `Membership.withMemberAndPlan`
  - `Membership.withMemberPlanAndPayments`
- Hibernate batch fetching is configured with `default_batch_fetch_size: 20`.
- JDBC batching is configured with `hibernate.jdbc.batch_size: 50`.
- Batch inserts use `EntityManager.persist`, `flush()`, and `clear()` in chunks.
- Batch updates update managed entities in chunks and clear the persistence context.
- DTO projections return lightweight membership rows for list screens.
- Slice pagination avoids count-query cost where totals are not required.
- Keyset pagination uses `startDate` and `id` as cursor values.
- Hibernate statistics are exposed through `HibernateStatisticsProvider`.
- Second-level cache and query cache examples are configured for stable plan data.
- Spring Cache is demonstrated for the active-plan dropdown use case.
- PostgreSQL performance indexes are collected in `db/chapter-8/performance-indexes.sql`.

## Repository examples

`MembershipRepository` now includes examples for:

- entity graph loading
- named entity graph loading
- DTO page queries with simplified count queries
- slice queries
- keyset pagination queries
- expired membership ID selection for chunked maintenance jobs

## Performance services

The `performance` package contains small services for book examples:

- `MembershipPerformanceQueryService`
- `MemberBatchImportService`
- `MembershipBatchUpdateService`
- `HibernateStatisticsProvider`
- `ActivePlanCacheService`

These classes are intentionally focused. They are teaching examples, not a full production performance framework.

## PostgreSQL indexes

The SQL file includes indexes for common access patterns:

- active memberships by status and start date
- expiring memberships by status and end date
- member membership history
- payment history
- partial active-membership lookups
- partial unique active-membership protection
- case-insensitive email lookup

## Practical guidance

Use the simplest correct optimization first:

- Use DTO projections for list screens.
- Use fetch joins or entity graphs for entity detail screens.
- Use batch fetching for repeated lazy access.
- Use Slice or keyset pagination when total pages are not required.
- Use indexes only for real query patterns.
- Use caches only for stable, frequently read data.
- Measure before and after every change.

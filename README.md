# Gym Membership — Spring Data JPA Book Project

This repository contains the evolving Gym Membership application used by the Spring Data JPA recipes.

## Branches

- `chapter-1` — persistence foundations through Recipe 1.20
- `chapter-2` — entity relationships and domain modeling through Recipe 2.16
- `chapter-3` — repository workflows through Recipe 3.20
- `chapter-4` — querying, reports, projections, and read models through Recipe 4.30

## Chapter 2 additions

- `Member` to `Membership` bidirectional one-to-many relationship
- `Membership` to `MembershipPlan` many-to-one relationship
- `Membership` to `Payment` one-to-many relationship
- Lazy loading for many-to-one associations
- Relationship helper methods that synchronize both sides
- Ordered membership and payment history using `@OrderBy`
- Safe cascade configuration without cascading deletes into shared or financial data
- `MemberProfile` shared primary-key one-to-one mapping using `@MapsId`
- `Membership` as the association entity between member and plan
- Aggregate-oriented repository boundary
- Date-range validation and overlap detection
- DTO examples to avoid direct entity serialization
- Initial Chapter 2 schema under `docs/database/chapter-2-schema.sql`

## Requirements

- Java 21
- Maven 3.6.3 or newer
- Docker Desktop, or PostgreSQL installed locally

Official resources:

- Spring Initializr: https://start.spring.io
- PostgreSQL for Windows: https://www.postgresql.org/download/windows/
- PostgreSQL ZIP binaries: https://www.enterprisedb.com/download-postgresql-binaries
- Docker Desktop for Windows: https://docs.docker.com/desktop/setup/install/windows-install/

## Start PostgreSQL

```powershell
docker compose up -d
docker compose ps
```

The container creates:

- Database: `gym_membership`
- User: `gym_app`
- Password: `gym_password`
- Port: `5432`

## Run the application

```powershell
mvn spring-boot:run
```

The `dev` profile is active by default. It uses Hibernate schema update for the learning environment and inserts one sample member, plan, membership, and payment.

## Run tests

```powershell
mvn test
```

## Switch branches

```powershell
git switch chapter-1
git switch chapter-2
git switch chapter-3
git switch chapter-4
```

Use `chapter-1` to view the persistence foundation, `chapter-2` for relationships, `chapter-3` for repository workflows, and `chapter-4` for querying examples.

## Chapter 3 branch

Switch to the Chapter 3 branch to review the Spring Data repository examples:

```bash
git switch chapter-3
```

This branch adds repository-driven workflows for member registration, updates, safe lookups, existence checks, counts, pagination, sorting, slice-based membership history, membership registration, payment recording, and API error handling.


## Chapter 4 branch

Switch to the Chapter 4 branch to review query examples:

```bash
git switch chapter-4
```

This branch adds derived queries, Query by Example, JPQL, fetch joins, aggregate summaries, bulk updates, safe bulk-delete examples, named queries, native PostgreSQL queries, scalar results, interface projections, DTO/record projections, dynamic projections, manual mapping, and MapStruct mapping.


## Branches

- `chapter-1` — persistence foundation
- `chapter-2` — entity relationships and aggregate boundaries
- `chapter-3` — repositories and workflows
- `chapter-4` — querying data
- `chapter-5` — dynamic search and reporting
- `chapter-6` — persistence context and transactions


## Chapter 11 branch

Switch to the Chapter 11 branch to review maintainable persistence architecture examples:

```bash
git switch chapter-11
```

This branch adds custom base repository infrastructure, command/query service separation, transactional service workflows, input/output DTO boundaries, domain events with after-commit listeners, an outbox pattern example, EntityManager-based custom repositories, stored procedure mapping, reporting read models, and the final architecture checklist.

## Branches updated

- `chapter-1` — persistence foundation
- `chapter-2` — entity relationships and aggregate boundaries
- `chapter-3` — repositories and workflows
- `chapter-4` — querying data
- `chapter-5` — dynamic search and reporting
- `chapter-6` — persistence context and transactions
- `chapter-7` — concurrency and data integrity
- `chapter-8` — performance
- `chapter-9` — schema protection and migrations
- `chapter-10` — testing the persistence layer
- `chapter-11` — maintainable persistence architecture


## Chapter 14 Capstone APIs

Chapter 14 adds Swagger UI and capstone endpoints for the completed gym membership workflow.

Swagger UI:

```text
/swagger-ui.html
/swagger-ui/index.html
```

Capstone endpoints:

```text
POST /api/capstone/members
POST /api/capstone/memberships
POST /api/capstone/payments/initial
GET  /api/capstone/memberships
POST /api/capstone/memberships/{membershipId}/renew
POST /api/capstone/memberships/{membershipId}/suspend
POST /api/capstone/memberships/{membershipId}/reactivate
POST /api/capstone/admin/memberships/expire
GET  /api/capstone/dashboard/management
```

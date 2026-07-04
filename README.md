# Gym Membership — Spring Data JPA Book Project

This repository contains the evolving Gym Membership application used by the Spring Data JPA recipes.

## Branches

- `chapter-1` — persistence foundations through Recipe 1.20
- `chapter-2` — entity relationships and domain modeling through Recipe 2.16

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
```

Use `chapter-1` to view the project before relationships were introduced. Use `chapter-2` for the latest model.

## Chapter 3 branch

Switch to the Chapter 3 branch to review the Spring Data repository examples:

```bash
git switch chapter-3
```

This branch adds repository-driven workflows for member registration, updates, safe lookups, existence checks, counts, pagination, sorting, slice-based membership history, membership registration, payment recording, and API error handling.

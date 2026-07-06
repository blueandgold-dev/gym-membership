# Gym Membership — Spring Data JPA Book Project

This repository contains the Gym Membership application used by the Spring Data JPA recipes.

The project is organized by chapter branches. Each branch represents a focused stage of the application, from persistence foundations to the final capstone APIs.

## Chapters and Branches

| Branch       | Chapter Focus                                 |
| ------------ | --------------------------------------------- |
| `chapter-1`  | Persistence foundation                        |
| `chapter-2`  | Entity relationships and aggregate boundaries |
| `chapter-3`  | Repositories and workflows                    |
| `chapter-4`  | Querying data                                 |
| `chapter-5`  | Dynamic search and reporting                  |
| `chapter-6`  | Persistence context and transactions          |
| `chapter-7`  | Concurrency and data integrity                |
| `chapter-8`  | Performance                                   |
| `chapter-9`  | Schema protection and migrations              |
| `chapter-10` | Testing the persistence layer                 |
| `chapter-11` | Maintainable persistence architecture         |
| `chapter-12` | Auditing and operational persistence patterns |
| `chapter-13` | Security-aware persistence workflows          |
| `chapter-14` | Capstone APIs and final application workflow  |

## Chapter 1 — Persistence Foundation

The `chapter-1` branch covers the persistence foundation for the application.

Topics include:

* Spring Boot project setup
* PostgreSQL configuration
* JPA entity basics
* Repository basics
* Development profile configuration
* Initial database-backed application structure

Switch to the branch:

```powershell
git switch chapter-1
```

## Chapter 2 — Entity Relationships and Aggregate Boundaries

The `chapter-2` branch covers entity relationships, relationship ownership, and aggregate-oriented modeling.

Topics include:

* `Member` to `Membership` bidirectional one-to-many relationship
* `Membership` to `MembershipPlan` many-to-one relationship
* `Membership` to `Payment` one-to-many relationship
* Lazy loading for many-to-one associations
* Relationship helper methods that synchronize both sides
* Ordered membership and payment history using `@OrderBy`
* Safe cascade configuration without cascading deletes into shared or financial data
* `MemberProfile` shared primary-key one-to-one mapping using `@MapsId`
* `Membership` as the association entity between member and plan
* Aggregate-oriented repository boundary
* Date-range validation and overlap detection
* DTO examples to avoid direct entity serialization
* Chapter 2 schema under `docs/database/chapter-2-schema.sql`

Switch to the branch:

```powershell
git switch chapter-2
```

## Chapter 3 — Repositories and Workflows

The `chapter-3` branch covers repository-driven workflows.

Topics include:

* Member registration workflows
* Member update workflows
* Safe lookup patterns
* Existence checks
* Count queries
* Pagination
* Sorting
* Slice-based membership history
* Membership registration
* Payment recording
* API error handling

Switch to the branch:

```powershell
git switch chapter-3
```

## Chapter 4 — Querying Data

The `chapter-4` branch covers practical query patterns.

Topics include:

* Derived queries
* Query by Example
* JPQL queries
* Fetch joins
* Aggregate summaries
* Bulk updates
* Safe bulk-delete examples
* Named queries
* Native PostgreSQL queries
* Scalar results
* Interface projections
* DTO and record projections
* Dynamic projections
* Manual mapping
* MapStruct mapping

Switch to the branch:

```powershell
git switch chapter-4
```

## Chapter 5 — Dynamic Search and Reporting

The `chapter-5` branch covers flexible search and reporting use cases.

Topics include:

* Dynamic filtering
* Search request DTOs
* Specification-style query composition
* Report-focused query models
* Optional search criteria
* Sorting and pagination for reports
* Read-oriented response models

Switch to the branch:

```powershell
git switch chapter-5
```

## Chapter 6 — Persistence Context and Transactions

The `chapter-6` branch covers persistence context behavior and transaction boundaries.

Topics include:

* Entity state transitions
* Managed and detached entities
* Dirty checking
* Transactional service methods
* Read-only transactions
* Transaction rollback behavior
* Transaction boundary design

Switch to the branch:

```powershell
git switch chapter-6
```

## Chapter 7 — Concurrency and Data Integrity

The `chapter-7` branch covers data consistency in concurrent workflows.

Topics include:

* Optimistic locking
* Pessimistic locking
* Version columns
* Concurrent update handling
* Duplicate prevention
* Database constraints
* Business rule enforcement at the persistence boundary

Switch to the branch:

```powershell
git switch chapter-7
```

## Chapter 8 — Performance

The `chapter-8` branch covers persistence performance patterns.

Topics include:

* N+1 query prevention
* Fetch joins
* Entity graphs
* Batch fetching
* Query tuning
* Projection-based reads
* Pagination performance considerations

Switch to the branch:

```powershell
git switch chapter-8
```

## Chapter 9 — Schema Protection and Migrations

The `chapter-9` branch covers schema safety and database migration practices.

Topics include:

* Schema validation
* Migration scripts
* Database change management
* Safer production schema practices
* Migration-friendly entity design
* Database initialization strategies

Switch to the branch:

```powershell
git switch chapter-9
```

## Chapter 10 — Testing the Persistence Layer

The `chapter-10` branch covers persistence testing.

Topics include:

* Repository tests
* Test data setup
* Transactional tests
* Integration testing
* Database-backed test scenarios
* Testcontainers-style database testing
* Persistence behavior verification

Switch to the branch:

```powershell
git switch chapter-10
```

## Chapter 11 — Maintainable Persistence Architecture

The `chapter-11` branch covers maintainable persistence architecture examples.

Topics include:

* Custom base repository infrastructure
* Command and query service separation
* Transactional service workflows
* Input and output DTO boundaries
* Domain events with after-commit listeners
* Outbox pattern example
* EntityManager-based custom repositories
* Stored procedure mapping
* Reporting read models
* Final architecture checklist

Switch to the branch:

```powershell
git switch chapter-11
```

## Chapter 12 — Auditing and Operational Persistence Patterns

The `chapter-12` branch covers operational persistence concerns.

Topics include:

* Auditing fields
* Created and modified timestamps
* User-aware persistence metadata
* Soft delete patterns
* Operational status tracking
* Administrative data views
* Persistence support for production operations

Switch to the branch:

```powershell
git switch chapter-12
```

## Chapter 13 — Security-Aware Persistence Workflows

The `chapter-13` branch covers persistence workflows that support secure application behavior.

Topics include:

* Security-aware data access
* User ownership checks
* Role-sensitive workflows
* Restricted administrative operations
* Safe API response boundaries
* Persistence rules for protected resources

Switch to the branch:

```powershell
git switch chapter-13
```

## Chapter 14 — Capstone APIs and Final Application Workflow

The `chapter-14` branch covers the completed gym membership workflow.

Topics include:

* Swagger UI
* Member registration API
* Membership registration API
* Initial payment API
* Membership listing API
* Membership renewal API
* Membership suspension API
* Membership reactivation API
* Membership expiration workflow
* Management dashboard API

Switch to the branch:

```powershell
git switch chapter-14
```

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

## Requirements

* Java 21
* Maven 3.6.3 or newer
* Docker Desktop, or PostgreSQL installed locally

Official resources:

* Spring Initializr: https://start.spring.io
* PostgreSQL for Windows: https://www.postgresql.org/download/windows/
* PostgreSQL ZIP binaries: https://www.enterprisedb.com/download-postgresql-binaries
* Docker Desktop for Windows: https://docs.docker.com/desktop/setup/install/windows-install/

## Start PostgreSQL

```powershell
docker compose up -d
docker compose ps
```

The container creates:

* Database: `gym_membership`
* User: `gym_app`
* Password: `gym_password`
* Port: `5432`

## Run the Application

```powershell
mvn spring-boot:run
```

The `dev` profile is active by default. It uses Hibernate schema update for the learning environment and inserts sample data.

## Run Tests

```powershell
mvn test
```

## Switch Branches

Use `git switch` to move between chapter branches:

```powershell
git switch chapter-1
git switch chapter-2
git switch chapter-3
git switch chapter-4
git switch chapter-5
git switch chapter-6
git switch chapter-7
git switch chapter-8
git switch chapter-9
git switch chapter-10
git switch chapter-11
git switch chapter-12
git switch chapter-13
git switch chapter-14
```

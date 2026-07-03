# Gym Membership — Spring Data JPA Recipes 1.1–1.20

A Java 21 and Spring Boot project implementing the book examples through Recipe 1.20.

## Included

- PostgreSQL and Docker Compose setup
- `dev` and `prod` Spring profiles
- Environment-variable overrides
- Hibernate SQL and bind-parameter logging in development
- Sequence-based identifiers
- Explicit column mappings and constraints
- `BigDecimal`-based monetary values
- `LocalDate` and `Instant` mappings
- String-mapped enums
- `EmailAddress` attribute converter
- Safe entity equality
- Safe, selective Lombok dependency (entities intentionally use explicit methods)
- `Address` and `Money` embeddables
- `AuditableEntity` using `@MappedSuperclass`

## Requirements

- Java 21
- Maven 3.6.3+ or an IDE with Maven support
- Docker Desktop, or PostgreSQL 17 installed locally

Official resources:

- Spring Initializr: https://start.spring.io
- PostgreSQL for Windows: https://www.postgresql.org/download/windows/
- PostgreSQL ZIP binaries: https://www.enterprisedb.com/download-postgresql-binaries
- Docker Desktop for Windows: https://docs.docker.com/desktop/setup/install/windows-install/

## Start PostgreSQL with Docker

```powershell
docker compose up -d
docker compose ps
```

The container creates:

- Database: `gym_membership`
- User: `gym_app`
- Password: `gym_password`
- Port: `5432`

Connect from inside the container:

```powershell
docker exec -it gym-membership-postgres psql -U gym_app -d gym_membership
```

Useful `psql` commands:

```text
\conninfo
\l
\dt
\d member
\q
```

## Run the application

The `dev` profile is the default:

```powershell
mvn spring-boot:run
```

Or explicitly:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
mvn spring-boot:run
```

On Linux/macOS:

```bash
SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run
```



## Run tests

```powershell
mvn test
```

or:

```bash
mvn test
```

## Production profile

The production profile requires external values:

```powershell
$env:SPRING_PROFILES_ACTIVE = "prod"
$env:DB_URL = "jdbc:postgresql://server:5432/gym_membership"
$env:DB_USERNAME = "gym_app"
$env:DB_PASSWORD = "replace-with-a-secret"
$env:DB_POOL_SIZE = "10"
```

Production uses `ddl-auto: validate`; manage the real production schema with migrations before deploying.

## Current model

Relationships are intentionally not mapped yet. `Membership` stores `memberId` and `planId`, while `Payment` stores `membershipId`. These scalar references are replaced with JPA relationships in Chapter 2.

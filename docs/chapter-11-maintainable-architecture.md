# Chapter 11 — Designing a Maintainable Persistence Architecture

This chapter organizes the Gym Membership persistence layer so the application can grow without turning repositories, services, and entities into tightly coupled code.

## What this chapter adds

- Custom base repository infrastructure
- Command and query service examples
- Transactional service methods that load aggregate roots
- Input DTOs and output DTOs for safe boundaries
- Domain events and `@TransactionalEventListener(AFTER_COMMIT)`
- A reliable outbox example for external event delivery
- Custom read repository using `EntityManager`
- Stored procedure and function mapping examples
- Reporting read model using a database view
- Final architecture checklist

## Main packages

```text
architecture/base
  BaseRepository
  BaseRepositoryImpl
  JpaRepositoryInfrastructureConfig

architecture/service
  MembershipCommandService
  MembershipQueryService
  MembershipReadRepositoryImpl
  RenewMembershipRequest
  MembershipRow

architecture/event
  MembershipRenewedEvent
  MembershipEventListener
  EmailService

architecture/outbox
  ReliableOutboxEvent
  ReliableOutboxRepository
  OutboxPublisher
  MessagePublisher

architecture/procedure
  MembershipProcedureRepository
  MembershipProcedureService
  MembershipSummaryDto
  MembershipRevenueRow

architecture/readmodel
  MembershipRevenueViewRepository
  MembershipReportingReadService
  MembershipRevenueViewRow
```

## Command flow

```text
Controller
-> request DTO
-> command service
-> transaction starts
-> aggregate root is loaded
-> domain method changes state
-> event is published
-> transaction commits
-> listener runs after commit
```

`MembershipCommandService` shows this flow through membership renewal.

## Query flow

```text
Controller
-> query service
-> read-only transaction
-> read repository
-> DTO/projection result
```

`MembershipQueryService` and `MembershipReadRepositoryImpl` return `MembershipRow` without exposing entities.

## Domain events

The service publishes `MembershipRenewedEvent` using `ApplicationEventPublisher`.

`MembershipEventListener` handles the event with:

```java
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
```

The listener runs only after the database transaction commits successfully.

## Outbox

`OutboxMembershipCommandService` stores `ReliableOutboxEvent` in the same transaction as the membership change.

`OutboxPublisher` runs later, publishes pending events, and marks them as processed.

This is safer for external systems than relying only on in-memory event listeners.

## Stored procedures and views

The SQL examples are in:

```text
src/main/resources/db/chapter-11/architecture.sql
```

They include:

- `reliable_outbox_event` table
- `calculate_member_summary` procedure
- `membership_revenue_report()` function
- `membership_revenue_view` view

Use these through Flyway or execute them manually in the learning database.

## Architecture checklist

```text
Are packages organized by business capability?
Are controllers thin?
Are transactions placed in services?
Are aggregate roots protected?
Are child entities modified through aggregate methods?
Are repositories focused?
Are queries separated from commands?
Are DTOs used at application boundaries?
Are reports using projections or views?
Are external side effects handled after commit or through outbox?
```

## Key idea

The persistence architecture should make the correct design easy to follow:

```text
Commands modify aggregates.
Queries return DTOs.
Repositories protect aggregate ownership.
Events separate side effects.
Outbox protects reliable delivery.
Views and projections keep reports fast.
```

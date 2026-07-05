# Chapter 6 — Managing Persistence Context and Transactions

This branch adds code examples for entity lifecycle states, dirty checking, flush timing, detached updates, and Spring transaction boundaries.

## Main additions

- `EntityLifecycleService` demonstrates transient, managed, detached, and removed entity states.
- `MemberPersistenceContextService` demonstrates `save`, `saveAndFlush`, manual `flush`, batch imports, safe detached updates, and `merge` behavior.
- `MembershipTransactionService` demonstrates cohesive transactional workflows for membership registration, renewal, rollback, isolation, and propagation modes.
- `AuditService` demonstrates `REQUIRES_NEW` for independent audit commits.
- `ExternalPaymentRegistrationService` keeps external gateway calls outside the database transaction.
- `OutboxEvent` demonstrates the outbox pattern for reliable after-commit integration.
- `Member.version` demonstrates optimistic locking for concurrent updates.
- `Membership.renewUntil(...)` supports transactional membership renewal.

## Design notes

- Use managed entities and dirty checking for normal updates.
- Use `saveAndFlush` only when database validation must happen early.
- Process large imports in chunks using `flush()` and `clear()`.
- Reload managed entities before applying update requests.
- Keep transaction boundaries in services.
- Use `readOnly = true` for query workflows.
- Use `REQUIRES_NEW` only when independent commit is intentional.
- Avoid external network calls inside database transactions.
- Use the outbox pattern for reliable external delivery.

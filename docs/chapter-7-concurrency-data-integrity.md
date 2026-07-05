# Chapter 7 — Handling Concurrency and Data Integrity

This chapter adds examples that reproduce and prevent common concurrency failures in the gym membership workflow.

## Added examples

- `@Version` on `Membership` for optimistic locking.
- Conflict handling through `MembershipConflictException` and `409 Conflict` responses.
- `findByIdForUpdate()` using `@Lock(PESSIMISTIC_WRITE)` and lock timeout hints.
- Guarded status updates with affected-row checks.
- Partial unique index for one active membership per member.
- Payment idempotency using `PaymentRequestRecord` and a unique idempotency key.
- Bounded retry support for transient database failures.
- Deadlock-safe examples using consistent locking and retry.

## Important database objects

```sql
alter table membership
    add column if not exists version bigint not null default 0;

create unique index if not exists uk_membership_one_active_per_member
    on membership(member_id)
    where status = 'ACTIVE';

create table if not exists payment_request (
    id bigint primary key,
    idempotency_key varchar(100) not null,
    payment_id bigint,
    status varchar(20) not null,
    constraint uk_payment_request_key unique (idempotency_key)
);
```

## Strategy guide

| Problem | Recommended protection |
| --- | --- |
| Normal stale edit | Optimistic locking |
| Short critical workflow | Pessimistic write lock |
| Simple status transition | Guarded atomic update |
| Rule must never be broken | Database constraint |
| Duplicate payment request | Idempotency key + unique constraint |
| Deadlock or lock timeout | Bounded retry with backoff |

## Notes

Optimistic locking is the default choice for normal edits. Pessimistic locking is useful when concurrent updates must be blocked immediately, but transactions must stay short. Database constraints remain the final protection for rules that must never be violated.

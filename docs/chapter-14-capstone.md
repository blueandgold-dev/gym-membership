# Chapter 14 — Capstone: Completing the Gym Membership System

This chapter combines the persistence techniques from the book into a complete workflow that can be tested through Swagger UI.

Swagger dependency added:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.8.9</version>
</dependency>
```

Swagger UI:

```text
/swagger-ui.html
/swagger-ui/index.html
```

## Capstone API endpoints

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

## Main workflow

1. Register a member.
2. Enroll the member in an active plan.
3. Record the initial payment using an idempotency key.
4. Search memberships using optional filters and stable pagination.
5. Renew the membership with payment and after-commit event notification.
6. Suspend and reactivate membership status while recording history.
7. Run automatic expiration in batches.
8. Generate the management dashboard using reporting projections.
9. Verify query counts, indexes, execution plans, and load behavior.
10. Complete production-readiness checks.

## Production support scripts

Chapter 14 adds:

```text
src/main/resources/db/chapter-14/capstone-support.sql
```

The script includes indexes and constraints for:

```text
unique active member email
payment idempotency key
membership search
payment history
dashboard queries
membership expiration
```

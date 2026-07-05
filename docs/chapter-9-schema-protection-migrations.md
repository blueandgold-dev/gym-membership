# Chapter 9 — Protecting Data and Evolving the Schema

This chapter adds examples for database-backed integrity and safe schema evolution.

## Added examples

- Spring Data JPA auditing with `@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, and `@LastModifiedBy`.
- `AuditorAware<String>` implementation that reads the current Spring Security principal and falls back to `system`.
- Soft delete and restore behavior for `Member`.
- Partial unique index pattern for active-member email uniqueness.
- Constraint-violation translation from `DataIntegrityViolationException` to domain exceptions.
- Hibernate Envers revision service for membership history.
- A dedicated `membership_status_history` table for business-readable status timelines.
- PostgreSQL constraint and migration examples in `src/main/resources/db/chapter-9/schema-protection.sql`.

## Important design choices

The database remains the final authority for rules that must never be broken. Java validation improves the user experience, but PostgreSQL constraints protect the data under concurrency and across all application entry points.

Soft deletes are used for members because memberships and payments are historical records. The application marks a member as deleted, but keeps the row so reports, payments, and audit trails remain connected.

Flyway should be introduced deliberately. The SQL file in this chapter is a teaching reference. In a real deployment, split it into focused `V...__description.sql` files under `db/migration` and test the sequence in staging before production.

## Safe migration sequence

Use expand and contract for risky schema changes:

1. Expand the schema with the new column or table.
2. Deploy compatible code that can work with both structures.
3. Backfill and validate existing data.
4. Switch reads and writes to the new structure.
5. Contract obsolete structures in a later release.

This protects rolling deployments and reduces downtime risk.

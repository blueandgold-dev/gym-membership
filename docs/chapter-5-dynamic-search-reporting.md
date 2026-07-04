# Chapter 5 — Building Dynamic Search and Reporting

This branch adds examples for flexible search screens and PostgreSQL-powered reports.

## Added examples

- JPA Specifications for membership search
- optional search criteria
- paginated search with DTO results
- Criteria API entity queries
- Criteria API joins and aggregate reports
- Querydsl dependency and dynamic predicate examples
- PostgreSQL CTE reports
- PostgreSQL window-function reports
- JSONB payment metadata mapping
- nested JSON filtering
- full-text member search
- read-only database view mapping
- dedicated reporting read model
- `@SqlResultSetMapping` examples
- SQL script for reporting indexes, JSONB, full-text search, and views

## Branches

```bash
git switch chapter-1
git switch chapter-2
git switch chapter-3
git switch chapter-4
git switch chapter-5
```

## Notes

The transactional model remains centered on `Member`, `MembershipPlan`, `Membership`, and `Payment`.
Chapter 5 adds read-oriented code beside that model instead of replacing it.

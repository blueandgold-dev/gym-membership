# Chapter 4 — Querying Gym Membership Data

This branch adds query examples for the Chapter 4 recipes.

## Added examples

- Derived queries for email, names, dates, booleans, nulls, `IN`, counts, existence checks, and result limits
- Nested property queries across `Payment -> Membership -> Member`
- Query by Example with `ExampleMatcher`
- JPQL queries, joins, fetch joins, aggregates, `GROUP BY`, and `HAVING`
- Bulk JPQL update for expired memberships
- Bulk delete example for disposable login sessions only
- Named queries on `Membership` and `Payment`
- Native PostgreSQL queries with count queries and scalar/interface projections
- Interface, open, DTO, record, and dynamic projections
- Manual entity-to-DTO mapping and MapStruct-based membership mapping

## Main files

- `member/MemberRepository.java`
- `membership/MembershipRepository.java`
- `payment/PaymentRepository.java`
- `query/Chapter4QueryService.java`
- `query/Chapter4QueryController.java`
- `membership/MembershipMapper.java`
- projection packages under `member`, `membership`, `payment`, and `plan`

## Notes

The write workflows from Chapter 3 remain intact. Chapter 4 primarily adds read models, reporting queries, projections, and maintenance query examples.

Payments and membership history are not bulk deleted. The bulk delete example is intentionally limited to disposable `LoginSession` records.

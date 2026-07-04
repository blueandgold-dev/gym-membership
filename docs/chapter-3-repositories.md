# Chapter 3 Repository Layer

This branch adds the repository and application workflow code for Chapter 3.

## Added

- Focused repositories for members, plans, memberships, and payments
- Member registration and update workflow
- Safe lookup with domain-specific not-found exceptions
- Email uniqueness check with database-error translation
- Pagination, sorting, stable ordering, and sort-field validation
- Slice-based membership history
- Membership registration workflow
- First payment recording workflow
- Dashboard count metrics
- API error translation with `@RestControllerAdvice`

## Main endpoints

- `POST /api/members`
- `GET /api/members`
- `GET /api/members/{memberId}`
- `PUT /api/members/{memberId}`
- `POST /api/members/{memberId}/deactivate`
- `POST /api/memberships`
- `POST /api/memberships/{membershipId}/payments`
- `GET /api/memberships/members/{memberId}/history`
- `GET /api/dashboard/metrics`

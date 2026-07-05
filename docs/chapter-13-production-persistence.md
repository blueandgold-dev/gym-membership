# Chapter 13 — Preparing the Persistence Layer for Production

This chapter reviews the completed persistence layer from an operations perspective.

## Recipes

1. Enabling production-safe SQL logging
2. Enabling Hibernate statistics
3. Monitoring slow queries
4. Monitoring database calls with Actuator
5. Monitoring HikariCP
6. Sizing the connection pool
7. Configuring connection timeouts
8. Detecting connection leaks
9. Handling deadlocks in production
10. Handling lock timeouts
11. Handling constraint violations
12. Handling database connection failures
13. Translating persistence exceptions
14. Retrying transient failures safely
15. Reviewing schema migrations before release
16. Reviewing database indexes
17. Reviewing transaction boundaries
18. Reviewing fetch strategies
19. Reviewing locking strategies
20. Preparing backup and restore
21. Load testing the persistence layer
22. Preparing a production persistence checklist

## Design Summary

Production readiness is not a single setting.

The application must be observable, recoverable, safe under concurrency, and predictable during failure.

This chapter adds examples for Actuator metrics, HikariCP monitoring, persistence exception translation, bounded retries, production configuration, PostgreSQL diagnostics, backup scripts, and release checklists.

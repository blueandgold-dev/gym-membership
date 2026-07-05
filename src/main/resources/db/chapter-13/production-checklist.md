# Production Persistence Checklist

- Migrations validated from empty database and previous release
- Constraints reviewed and named clearly
- Indexes checked against real queries
- Slow query threshold configured
- HikariCP pool sized for all app instances
- Connection timeouts aligned with infrastructure
- Transaction boundaries reviewed
- Fetch plans reviewed for list and detail screens
- Locking strategies documented
- Retry behavior documented
- Persistence exceptions translated
- Actuator health and metrics secured
- PostgreSQL monitoring enabled
- Backups scheduled and encrypted
- Restore procedure tested

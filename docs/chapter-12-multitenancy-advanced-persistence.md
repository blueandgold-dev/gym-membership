# Chapter 12 — Multitenancy and Advanced Persistence

This optional chapter extends the gym membership system into a SaaS platform for multiple gym businesses.

## Recipes

1. Understanding multitenancy models
2. Implementing shared-schema multitenancy
3. Implementing schema-based multitenancy
4. Implementing database-per-tenant routing
5. Testing tenant isolation
6. Choosing the right multitenancy strategy

## Design Summary

Start with shared-schema multitenancy unless isolation, compliance, or enterprise requirements justify a more complex model.

Use schema-per-tenant when each gym needs stronger separation but can still share one database server.

Use database-per-tenant when tenants need strict isolation, tenant-specific backup and restore, or dedicated performance tuning.

The examples in this chapter show tenant context resolution, tenant-owned entities, tenant-aware repositories, schema routing, DataSource routing, tenant provisioning, and tenant isolation tests.

-- Schema-per-tenant example.

create schema if not exists gym_alpha;
create schema if not exists gym_beta;

-- Run the same Flyway tenant migrations against each schema.
-- Example: Flyway.configure().schemas("gym_alpha").defaultSchema("gym_alpha").migrate();

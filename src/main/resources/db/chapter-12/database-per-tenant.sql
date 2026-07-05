-- Database-per-tenant provisioning outline.

-- create database gym_alpha_db owner gym_alpha_user;
-- grant all privileges on database gym_alpha_db to gym_alpha_user;
-- run Flyway migrations against jdbc:postgresql://host:5432/gym_alpha_db

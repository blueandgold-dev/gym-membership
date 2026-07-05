-- Example initial Flyway migration for a fresh gym database.
-- Put this under src/main/resources/db/migration only when starting a new schema from scratch.

create sequence member_sequence start with 1 increment by 50;

create table member (
    id bigint primary key,
    first_name varchar(100) not null,
    last_name varchar(100) not null,
    email varchar(150) not null,
    active boolean not null default true,
    deleted boolean not null default false,
    deleted_at timestamptz,
    deleted_by varchar(100),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    created_by varchar(100) not null default 'system',
    updated_by varchar(100) not null default 'system',
    version bigint not null default 0
);

create unique index uk_active_member_email_lower
    on member(lower(email))
    where deleted = false;

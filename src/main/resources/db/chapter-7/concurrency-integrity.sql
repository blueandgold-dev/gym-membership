-- Chapter 7 supporting DDL examples.
-- Use Flyway or your migration tool in a real project.

alter table membership
    add column if not exists version bigint not null default 0;

create unique index if not exists uk_membership_one_active_per_member
    on membership(member_id)
    where status = 'ACTIVE';

create sequence if not exists payment_request_sequence start with 1 increment by 50;

create table if not exists payment_request (
    id bigint primary key,
    idempotency_key varchar(100) not null,
    payment_id bigint,
    status varchar(20) not null,
    constraint uk_payment_request_key unique (idempotency_key)
);

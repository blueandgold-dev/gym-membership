-- Chapter 9 examples: PostgreSQL constraints, soft deletes, status history, and safe migration patterns.
-- Keep this file as a teaching reference. Move statements into versioned Flyway files when applying them.

alter table member
    add column if not exists created_by varchar(100) not null default 'system',
    add column if not exists updated_by varchar(100) not null default 'system',
    add column if not exists deleted boolean not null default false,
    add column if not exists deleted_at timestamptz,
    add column if not exists deleted_by varchar(100),
    add column if not exists restored_at timestamptz,
    add column if not exists restored_by varchar(100);

create unique index if not exists uk_active_member_email_lower
    on member(lower(email))
    where deleted = false;

alter table membership_plan
    add column if not exists created_by varchar(100) not null default 'system',
    add column if not exists updated_by varchar(100) not null default 'system';

alter table membership
    add column if not exists created_by varchar(100) not null default 'system',
    add column if not exists updated_by varchar(100) not null default 'system';

alter table payment
    add column if not exists created_by varchar(100) not null default 'system',
    add column if not exists updated_by varchar(100) not null default 'system';

alter table membership
    add constraint uk_membership_member_start_date
    unique (member_id, start_date);

alter table membership
    add constraint chk_membership_date_range
    check (end_date >= start_date);

alter table membership_plan
    add constraint chk_membership_plan_price_positive
    check (price_amount >= 0);

alter table payment
    add constraint chk_payment_amount_positive
    check (amount > 0);

create sequence if not exists membership_status_history_sequence
    start with 1
    increment by 50;

create table if not exists membership_status_history (
    id bigint primary key,
    membership_id bigint not null,
    old_status varchar(30),
    new_status varchar(30) not null,
    reason varchar(255),
    changed_at timestamptz not null,
    changed_by varchar(100) not null,

    constraint fk_membership_status_history_membership
        foreign key (membership_id)
        references membership(id)
);

create index if not exists idx_membership_status_history_membership_changed_at
    on membership_status_history(membership_id, changed_at desc, id desc);

-- Safe non-nullable-column pattern:
-- 1. alter table membership_plan add column code varchar(50);
-- 2. update membership_plan set code = upper(replace(name, ' ', '_')) where code is null;
-- 3. alter table membership_plan alter column code set not null;
-- 4. alter table membership_plan add constraint uk_membership_plan_code unique (code);

-- Safe column rename/type-change pattern:
-- 1. add replacement column
-- 2. write both old and new columns
-- 3. backfill and validate
-- 4. switch application reads
-- 5. drop obsolete column in a later release

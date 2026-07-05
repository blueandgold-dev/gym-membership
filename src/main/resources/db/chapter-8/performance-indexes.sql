-- Chapter 8 performance indexes for PostgreSQL.

-- Common membership filtering and sorting.
create index if not exists idx_membership_status_start_date_id
    on membership(status, start_date desc, id desc);

create index if not exists idx_membership_status_end_date
    on membership(status, end_date);

-- Member history and active lookup.
create index if not exists idx_membership_member_start_date
    on membership(member_id, start_date desc);

create index if not exists idx_membership_member_status
    on membership(member_id, status);

-- Payment history.
create index if not exists idx_payment_membership_paid_at
    on payment(membership_id, paid_at desc);

-- Partial index for common active-membership lookups.
create index if not exists idx_membership_active_member
    on membership(member_id)
    where status = 'ACTIVE';

-- Partial unique index for one active membership per member.
create unique index if not exists uk_membership_one_active_per_member
    on membership(member_id)
    where status = 'ACTIVE';

-- Expression index for case-insensitive email lookup.
create unique index if not exists uk_member_email_lower
    on member(lower(email));

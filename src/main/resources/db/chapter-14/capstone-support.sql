-- Chapter 14 capstone support objects.

-- Registering members: unique active email.
create unique index if not exists uk_member_email_active
on member (lower(email))
where deleted = false;

-- Recording and retrying payments safely.
create unique index if not exists uk_payment_idempotency_key
on payment (idempotency_key)
where idempotency_key is not null;

-- Searching memberships with stable pagination.
create index if not exists idx_membership_status_start_id
on membership (status, start_date desc, id desc);

create index if not exists idx_membership_member_start_id
on membership (member_id, start_date desc, id desc);

create index if not exists idx_membership_plan_status_start_id
on membership (plan_id, status, start_date desc, id desc);

-- Dashboard and expiration queries.
create index if not exists idx_membership_status_end_date
on membership (status, end_date, id);

create index if not exists idx_payment_status_paid_at
on payment (status, paid_at);

create index if not exists idx_payment_membership_paid_at
on payment (membership_id, paid_at desc);

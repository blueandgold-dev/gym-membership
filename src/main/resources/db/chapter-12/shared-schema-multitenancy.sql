-- Shared-schema multitenancy examples.

alter table member add column if not exists tenant_id bigint;
alter table membership add column if not exists tenant_id bigint;
alter table membership_plan add column if not exists tenant_id bigint;
alter table payment add column if not exists tenant_id bigint;

create unique index if not exists uk_member_email_per_tenant
on member (tenant_id, lower(email))
where deleted = false;

create unique index if not exists uk_membership_one_active_per_tenant_member
on membership (tenant_id, member_id)
where status = 'ACTIVE';

create index if not exists idx_membership_tenant_status_dates
on membership (tenant_id, status, start_date, end_date);

create index if not exists idx_payment_tenant_membership_paid_at
on payment (tenant_id, membership_id, paid_at desc);

alter table member
add constraint uk_member_tenant_id_id unique (tenant_id, id);

alter table membership
add constraint fk_membership_member_tenant
foreign key (tenant_id, member_id)
references member (tenant_id, id);

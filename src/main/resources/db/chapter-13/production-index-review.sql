-- Inspect index usage.

select
    schemaname,
    relname as table_name,
    indexrelname as index_name,
    idx_scan
from pg_stat_user_indexes
order by idx_scan asc;

-- Common gym-system indexes.

create index if not exists idx_membership_tenant_status_start_date
on membership (tenant_id, status, start_date desc, id desc);

create index if not exists idx_payment_tenant_membership_paid_at
on payment (tenant_id, membership_id, paid_at desc);

-- Example seed-data migration. Requires a unique constraint on membership_plan(code).

insert into membership_plan (
    code,
    name,
    duration_months,
    price_amount,
    price_currency,
    active,
    created_at,
    updated_at,
    created_by,
    updated_by
)
values
    ('MONTHLY', 'Monthly', 1, 50.00, 'USD', true, now(), now(), 'system', 'system'),
    ('QUARTERLY', 'Quarterly', 3, 135.00, 'USD', true, now(), now(), 'system', 'system'),
    ('ANNUAL', 'Annual', 12, 480.00, 'USD', true, now(), now(), 'system', 'system')
on conflict (code)
do update set
    name = excluded.name,
    duration_months = excluded.duration_months,
    price_amount = excluded.price_amount,
    active = excluded.active,
    updated_at = now(),
    updated_by = 'system';

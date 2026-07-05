create table if not exists reliable_outbox_event (
    id uuid primary key,
    aggregate_type varchar(100) not null,
    aggregate_id bigint not null,
    event_type varchar(150) not null,
    payload jsonb not null,
    status varchar(30) not null,
    created_at timestamp with time zone not null,
    processed_at timestamp with time zone,
    retry_count int not null default 0,
    last_error text
);

create index if not exists ix_reliable_outbox_pending
    on reliable_outbox_event(status, created_at, id)
    where status = 'PENDING';

create or replace procedure calculate_member_summary(
    in p_member_id bigint,
    out p_active_count int,
    out p_total_paid numeric
)
language plpgsql
as $$
begin
    select count(*)
      into p_active_count
      from membership
     where member_id = p_member_id
       and status = 'ACTIVE';

    select coalesce(sum(p.amount), 0)
      into p_total_paid
      from payment p
      join membership m
        on m.id = p.membership_id
     where m.member_id = p_member_id
       and p.status = 'COMPLETED';
end;
$$;

create or replace function membership_revenue_report()
returns table (
    plan_name text,
    active_count bigint,
    total_paid numeric
)
language sql
as $$
    select
        mp.name,
        count(distinct m.id),
        coalesce(sum(p.amount), 0)
      from membership_plan mp
      left join membership m
        on m.plan_id = mp.id
      left join payment p
        on p.membership_id = m.id
     group by mp.name
$$;

create or replace view membership_revenue_view as
select
    m.id as membership_id,
    concat(mem.first_name, ' ', mem.last_name) as member_name,
    mp.name as plan_name,
    m.status,
    m.start_date,
    m.end_date,
    coalesce(sum(p.amount), 0) as total_paid
from membership m
join member mem
  on mem.id = m.member_id
join membership_plan mp
  on mp.id = m.plan_id
left join payment p
  on p.membership_id = m.id
group by
    m.id,
    mem.first_name,
    mem.last_name,
    mp.name,
    m.status,
    m.start_date,
    m.end_date;

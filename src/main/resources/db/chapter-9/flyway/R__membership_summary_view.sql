-- Example repeatable Flyway migration for a reporting view.

create or replace view membership_summary_view as
select
    m.id as membership_id,
    member.first_name,
    member.last_name,
    plan.name as plan_name,
    m.status,
    m.start_date,
    m.end_date
from membership m
join member on member.id = m.member_id
join membership_plan plan on plan.id = m.plan_id;

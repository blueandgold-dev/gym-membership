-- Enable once per database when pg_stat_statements is available.
create extension if not exists pg_stat_statements;

select
    query,
    calls,
    total_exec_time,
    mean_exec_time,
    max_exec_time
from pg_stat_statements
order by total_exec_time desc
limit 20;

-- Example plan inspection.
explain analyze
select *
from membership
where tenant_id = 1
  and status = 'ACTIVE'
order by start_date desc;

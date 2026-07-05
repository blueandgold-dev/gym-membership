create sequence member_sequence start with 1 increment by 50;

create table member (
    id bigint primary key,
    first_name varchar(100) not null,
    last_name varchar(100) not null,
    email varchar(150) not null,
    active boolean not null default true,
    deleted boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    created_by varchar(100) not null default 'migration',
    updated_by varchar(100) not null default 'migration',
    version bigint not null default 0
);

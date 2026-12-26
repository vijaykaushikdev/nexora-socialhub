create table if not exists entries(id bigint generated always as identity primary key, kind varchar(20) not null, title varchar(200) not null, detail varchar(4000) not null);

alter table entries add column if not exists share_token uuid unique;

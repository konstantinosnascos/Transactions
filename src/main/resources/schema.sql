drop table if exists transaction_log;
drop table if exists  account;

create table account
(account_id serial primary key,
owner_name varchar(99) not null,
balance decimal(12,2) not null default 0,
created_at timestamp default now());

create table transaction_log
(transaction_log_id serial primary key,
from_account_id int references account(account_id),
to_account_id int references account(account_id),
amount decimal(12,2) not null,
status varchar(30) not null,
error_message text,
created_at timestamp default now());
--för att spara loggar körs transaktionerna här i ->undviker problem med rollback

alter table prices
    add column where_to varchar(30) not null;
alter table prices
    add column price numeric(19, 3) not null default 0;
alter table prices
    add column extra_payment_uzs numeric(19, 3) not null default 0;
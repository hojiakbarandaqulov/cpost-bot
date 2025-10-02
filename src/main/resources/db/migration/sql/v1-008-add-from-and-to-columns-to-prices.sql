alter table prices
    add column from_weight numeric(19, 3) not null default 0;
alter table prices
    add column to_weight numeric(19, 3) not null default 0;
alter table prices
    add column to_tashkent_office numeric(19, 3) default 0;
alter table prices
    add column to_region_center numeric(19, 3) default 0;
alter table prices
    drop column value;


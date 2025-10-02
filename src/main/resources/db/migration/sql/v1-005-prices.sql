create sequence price_id_seq as int minvalue 1 start with 1 increment by 1;

create table prices
(
    id        int not null,
    direction varchar(20) not null,
    value     numeric(19, 3) not null
);

alter table prices
    alter column id set default nextval('price_id_seq');
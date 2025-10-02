create sequence currency_id_seq as int minvalue 1 start with 1 increment by 1;

create table currencies
(
    id    int not null,
    value numeric(19, 3) not null
);

alter table currencies
    alter column id set default nextval('currency_id_seq');

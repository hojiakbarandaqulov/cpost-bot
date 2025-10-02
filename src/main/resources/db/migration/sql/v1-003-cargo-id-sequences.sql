create sequence cargo_id_sequences_id_seq as int minvalue 1 start with 1 increment by 1;

create table cargo_id_sequences
(
    id     int    not null,
    region text   not null,
    next   bigint not null
);

alter table cargo_id_sequences
    alter column id set default nextval('cargo_id_sequences_id_seq');


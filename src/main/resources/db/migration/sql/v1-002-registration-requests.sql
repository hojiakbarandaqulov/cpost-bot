create sequence registration_requests_id_seq as int minvalue 1 start with 1 increment by 1;

create table registration_requests
(
    id                     int       not null,
    user_id                bigint    not null,
    name                   text      not null,
    phone                  text      not null,
    passport_series        text      not null,
    pinfl                  text      not null,
    date_of_birth          text      not null,
    address                text      not null,
    region                 text      not null,
    passport_file_id_front text      not null,
    passport_file_id_back  text      not null,
    auto_cargo_id          text,
    avia_cargo_id          text,
    status                 text      not null,
    created_at             timestamp not null
);


alter table registration_requests
    add constraint registration_requests_id_pkey primary key (id);

alter table registration_requests
    add constraint registration_requests_user_id_fkey foreign key (user_id) references users(id);

alter table registration_requests
    alter column id set default nextval('registration_requests_id_seq');


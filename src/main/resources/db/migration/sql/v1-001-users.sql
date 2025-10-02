create sequence user_id_seq as int minvalue 1 start with 1 increment by 1;

create table users
(
    id               int  not null,
    chat_id          bigint,
    auto_cargo_id    text,
    avia_cargo_id    text,
    passport_file_id_front text,
    passport_file_id_back text,
    lang             text,
    status           text,
    role             text not null,
    registered       boolean
);


alter table users
    add constraint users_id_pkey primary key (id);

alter table users
    add constraint users_chat_id_key unique (chat_id);

alter table users
    alter column id set default nextval('user_id_seq');


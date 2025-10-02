create sequence photo_search_request_id_seq as int minvalue 1 start with 1 increment by 1;

create table photo_search_requests
(
    id         int  not null,
    party_name text not null,
    cargo_id   text not null,
    url        text,
    weight     numeric(19, 3)
);

alter table photo_search_requests
    alter column id set default nextval('photo_search_request_id_seq');



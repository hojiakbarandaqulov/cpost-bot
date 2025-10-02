alter table photo_search_requests
    add column user_id int default null references users (id);

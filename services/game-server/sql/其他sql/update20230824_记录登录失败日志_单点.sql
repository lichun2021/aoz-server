alter table c_bundle_error
    add type int default 0 null,
    add log_user_id bigint default 0 null,
    add country_code varchar(50) null;

create index country_code
    on c_bundle_error (country_code);

create index log_user_id
    on c_bundle_error (log_user_id);
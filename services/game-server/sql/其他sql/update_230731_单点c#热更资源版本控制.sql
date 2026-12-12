alter table c_bundle_config
    add preview_version varchar(100) null,
    add preview_bundle_url varchar(200) null,
    add bundle_group int default 0 null;
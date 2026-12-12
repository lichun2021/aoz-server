drop index user_id on user_package_gift;

create index user_id
    on user_package_gift (user_id, rewarded);
alter table `user_info_ext`
add column `create_group_chat_time` varchar(200) default '';

alter table `alliance`
add column `daily_create_group_chat_count` int default 0,
add column `last_create_group_chat_time` int default 0;
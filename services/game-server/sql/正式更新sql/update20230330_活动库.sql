ALTER TABLE `server_valve`
    ADD COLUMN `bot_v4_params`   VARCHAR(200) DEFAULT ''   NULL COMMENT '脱机脚本参数:连续n次相同的时间差,连续n组相同的时间差,建筑操作次,是否开启封禁' AFTER `titan_ad_popup`,
    ADD COLUMN `ban_ip_duration` INT(11)      DEFAULT '24' NULL COMMENT '脚本号IP禁用时长' AFTER `bot_v4_params`;


alter table server_valve
    add open_check_normal_user tinyint default 0 null,
    add refresh_normal_user_time int default 10 null,
    add detect_normal_user_time int default 15 null;
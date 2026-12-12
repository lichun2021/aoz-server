CREATE TABLE `give_flower_user` (
  `id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `language` int(10) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `sys_icon` bigint(20) NOT NULL DEFAULT '0',
  `cus_icon` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `kingdom_member_gid` int(10) NOT NULL DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `alliance_name` varchar(1000) DEFAULT NULL,
  `alliance_short_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `give_flower_user_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `group_id` int(10) DEFAULT '0',
  `flower_score` int(10) DEFAULT '0',
  `flower_refresh_time` bigint(20) NOT NULL DEFAULT '0',
  `give_flower_score` int(10) DEFAULT '0',
  `give_flower_refresh_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_group` (`activity_id`, `group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

alter table super_cycle_match
    add lvl39_41 int default 0 null after lvl36_38;
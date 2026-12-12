CREATE TABLE `group_purchasing_server` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `activity_id` bigint(20) DEFAULT NULL,
   `server_id` int(11) DEFAULT NULL,
   `personal_rank_reward` tinyint(4) DEFAULT '0',
   `alliance_rank_reward` tinyint(4) DEFAULT '0',
   `server_rank_reward` tinyint(4) DEFAULT '0',
   `personal_noti` tinyint(4) DEFAULT '0',
   `alliance_noti` tinyint(4) DEFAULT '0',
   `server_noti` tinyint(4) DEFAULT '0',
   `lottery_reward` tinyint(4) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_server` (`activity_id`,`server_id`) USING BTREE,
   KEY `server` (`server_id`) USING BTREE
 ) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_act` (
   `act_id` bigint(20) NOT NULL DEFAULT '0',
   `start_time` bigint(20) DEFAULT NULL,
   `end_time` bigint(20) DEFAULT NULL,
   `purchasing_time` bigint(20) DEFAULT NULL,
   `lottery_settle` tinyint(4) DEFAULT '0',
   PRIMARY KEY (`act_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_alli_info` (
   `id` bigint(20) NOT NULL,
   `name` varchar(1000) DEFAULT NULL,
   `short_name` varchar(1000) DEFAULT NULL,
   `language` int(10) DEFAULT NULL,
   `flag` varchar(45) NOT NULL,
   `custom_flag` bigint(20) NOT NULL DEFAULT '0',
   `custom_flag_effect` int(10) NOT NULL DEFAULT '0',
   `power` bigint(20) NOT NULL DEFAULT '0',
   `server_id` int(10) NOT NULL,
   `demolish` tinyint(4) DEFAULT '0',
   `member_count` int(10) DEFAULT '0',
   `dismiss` tinyint(4) DEFAULT '0',
   `familys` varchar(1000) DEFAULT '',
   PRIMARY KEY (`id`),
   KEY `server_id` (`server_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `group_purchasing_user_info` (
   `id` bigint(20) NOT NULL,
   `name` varchar(1000) DEFAULT NULL,
   `language` int(10) DEFAULT NULL,
   `alliance_id` bigint(20) NOT NULL DEFAULT '0',
   `sys_icon` bigint(20) NOT NULL DEFAULT '0',
   `cus_icon` bigint(20) NOT NULL DEFAULT '0',
   `server_id` int(10) NOT NULL DEFAULT '0',
   `kingdom_member_gid` int(10) NOT NULL DEFAULT '0',
   `power` bigint(20) NOT NULL DEFAULT '0',
   `city_level` int(10) NOT NULL DEFAULT '0',
   `user_level` int(10) NOT NULL DEFAULT '0',
   `alliance_rank` int(10) NOT NULL DEFAULT '0',
   `icon_box` int(10) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `alliance_id` (`alliance_id`) USING BTREE,
   KEY `server_id` (`server_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `group_purchasing_server_config` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `extranet_ip` varchar(1000) DEFAULT NULL,
   `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
   `extranet_http_port` int(11) NOT NULL DEFAULT '0',
   `intranet_ip` varchar(1000) DEFAULT NULL,
   `intranet_port` int(11) NOT NULL DEFAULT '0',
   `status` int(11) NOT NULL DEFAULT '0',
   PRIMARY KEY (`id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_cross_user_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `user_id` bigint(20) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT '0',
   `score` bigint(20) DEFAULT '0',
   `group_id` int(11) DEFAULT '0',
   `lottery` varchar(45) DEFAULT NULL,
   `refresh_time` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_user` (`act_id`,`group_id`,`user_id`),
   KEY `user` (`user_id`) USING BTREE,
   KEY `act_rank` (`act_id`,`group_id`,`user_id`,`score`,`refresh_time`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_score_operate` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT '0',
   `user_id` bigint(20) DEFAULT '0',
   `alliance_id` bigint(20) DEFAULT '0',
   `server_id` int(11) DEFAULT '0',
   `score` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_cross_alliance_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT NULL,
   `group_id` int(11) DEFAULT NULL,
   `score` int(11) DEFAULT NULL,
   `refresh_time` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_alli` (`act_id`,`alliance_id`),
   KEY `alli` (`alliance_id`),
   KEY `act_group` (`act_id`,`group_id`),
   KEY `act_rank` (`act_id`,`group_id`,`alliance_id`,`score`,`refresh_time`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_cross_alliance_reward` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT '0',
   `alliance_id` bigint(20) DEFAULT '0',
   `reward` int(11) DEFAULT '0',
   `buff_gid` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `act_alli` (`act_id`,`alliance_id`),
   KEY `alli` (`alliance_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_cross_server_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `server_id` int(11) DEFAULT NULL,
   `group_id` int(11) DEFAULT NULL,
   `score` int(11) DEFAULT NULL,
   `refresh_time` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_server` (`act_id`,`server_id`) USING BTREE,
   KEY `act_group` (`act_id`,`group_id`),
   KEY `server` (`server_id`),
   KEY `act_rank` (`act_id`,`group_id`,`score`,`refresh_time`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_cross_server_reward` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT '0',
   `server_id` int(11) DEFAULT '0',
   `reward` int(11) DEFAULT '0',
   `buff_gid` varchar(45) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `act_server` (`act_id`,`server_id`),
   KEY `server` (`server_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_achieve` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `group_id` int(11) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT NULL,
   `server_id` int(11) DEFAULT NULL,
   `user_id` bigint(20) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_group` (`act_id`,`group_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_lottery` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `group_id` int(11) DEFAULT NULL,
   `first_prize` varchar(45) DEFAULT NULL,
   `second_prize` varchar(45) DEFAULT NULL,
   `third_prize` varchar(45) DEFAULT NULL,
   `first_prize_index` varchar(100) DEFAULT NULL,
   `second_prize_index` varchar(100) DEFAULT NULL,
   `third_prize_index` varchar(100) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_group` (`act_id`,`group_id`),
   KEY `group` (`group_id`) USING BTREE
 ) ENGINE=InnoDB AUTO_INCREMENT=127 DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_lottery_result` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `group_id` int(11) DEFAULT NULL,
   `lottery_type` int(11) DEFAULT NULL,
   `user_id` bigint(20) DEFAULT NULL,
   `server_id` int(11) DEFAULT NULL,
   `lottery` varchar(45) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_user` (`act_id`,`user_id`) USING BTREE,
   KEY `act_server` (`act_id`,`server_id`) USING BTREE,
   KEY `act_group` (`act_id`,`group_id`,`lottery_type`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
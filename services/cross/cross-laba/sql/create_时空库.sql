CREATE TABLE `cross_laba_act_info` (
  `activity_id` bigint(20) NOT NULL,
  `mojo` int(11) NOT NULL,
  `history_reward` int(11) DEFAULT '0',
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `group_id` bigint(20) DEFAULT '1',
  `battle_server_id` int(11) DEFAULT '0',
  `server_ids` varchar(2000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `group_id` (`group_id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8;

CREATE TABLE `cross_laba_act_mojo_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) NOT NULL,
  `mojo` int(11) NOT NULL,
  `group_id` bigint(20) DEFAULT '1',
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `group_id` (`group_id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;


CREATE TABLE `cross_laba_act_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `reward_id` int(10) NOT NULL DEFAULT '0',
  `reward_count` int(10) NOT NULL DEFAULT '0',
  `rate` int(10) NOT NULL DEFAULT '0',
  `reward_time` int(10) NOT NULL DEFAULT '0',
  `total_count` int(10) NOT NULL DEFAULT '0',
  `day_count` int(10) NOT NULL DEFAULT '0',
  `last_reward` varchar(1000) DEFAULT NULL,
  `last_time` int(10) DEFAULT '0',
  `group_id` bigint(20) DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `group_id` (`group_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10000 DEFAULT CHARSET=utf8;

CREATE TABLE `cross_laba_alli_info` (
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
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_laba_server_config` (
  `id` bigint(20) NOT NULL ,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_laba_user_info` (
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
  `tower_level` int(10) NOT NULL DEFAULT '0',
  `city_node_id` bigint(20) DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `kingdom_helper_gid` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

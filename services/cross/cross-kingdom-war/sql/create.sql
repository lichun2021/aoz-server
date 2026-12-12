CREATE TABLE `space_alliance` (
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
  `power_rank` int(10) NOT NULL DEFAULT '0',
  `chief_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_server` (
  `id` int(10) NOT NULL DEFAULT '0',
  `kingdom_alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `kingdom_name` varchar(2000) DEFAULT '',
  `kingdom_flag` int(10) DEFAULT '0',
  `king_id` bigint(20) DEFAULT '0',
  `king_name` varchar(2000) DEFAULT '',
  `king_alli_power` bigint(20) DEFAULT '0',
  `top100` bigint(20) DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_server_cycle_group` (
  `id` int(10) NOT NULL DEFAULT '0',
  `start_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_server_ext` (
  `id` int(10) NOT NULL DEFAULT '0',
  `open` tinyint(4) DEFAULT '0',
  `pool` varchar(2000) DEFAULT NULL,
  `xp` bigint(20) NOT NULL DEFAULT '0',
  `loop_start_time` bigint(20) NOT NULL DEFAULT '0',
  `win_count` int(10) DEFAULT '0',
  `lose_count` int(10) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_user` (
  `id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `language` int(10) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `sys_icon` bigint(20) NOT NULL DEFAULT '0',
  `cus_icon` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `kingdom_member_gid` int(10) NOT NULL DEFAULT '0',
  `power` bigint(20) NOT NULL DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attack_server_id` bigint(20) NOT NULL DEFAULT '0',
  `defend_server_id` bigint(20) NOT NULL DEFAULT '0',
  `start_time` bigint(20) NOT NULL DEFAULT '0',
  `finish_time` bigint(20) NOT NULL DEFAULT '0',
  `week_start` bigint(20) DEFAULT '0',
  `loop_start` bigint(20) NOT NULL DEFAULT '0',
  `status` int(10) NOT NULL DEFAULT '0',
  `result` int(10) NOT NULL DEFAULT '0',
  `attack_score` bigint(20) DEFAULT '0',
  `defend_score` bigint(20) DEFAULT '0',
  `attack_kick` int(10) DEFAULT '0',
  `defend_recall` int(10) DEFAULT '0',
  `defend_kick` int(10) DEFAULT '0',
  `attack_recall` int(10) DEFAULT '0',
  `attack_declared` int(10) DEFAULT '0',
  `defend_declared` int(10) DEFAULT '0',
  `attack_reminded` int(10) DEFAULT '0',
  `defend_reminded` int(10) DEFAULT '0',
  `attack_rewarded` int(10) DEFAULT '0',
  `defend_rewarded` int(10) DEFAULT '0',
  `r_w` int(10) DEFAULT '0',
  `r_m` int(10) DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `attack_server_id_normal` (`attack_server_id`) USING BTREE,
  KEY `defend_server_id_normal` (`defend_server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_war_alliance_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `alliance_id_normal` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_war_user_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_kingdom_server_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `revenge_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `atk_svr` int(10) DEFAULT '0',
  `def_svr` int(10) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `atk_d` int(10) DEFAULT '0',
  `def_d` int(10) DEFAULT '0',
  `user_id` bigint(20) DEFAULT '0',
  `c_t` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `atk_svr_normal` (`atk_svr`) USING BTREE,
  KEY `def_svr_normal` (`def_svr`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `revenge_enemy` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `atk_svr` int(10) DEFAULT '0',
  `def_svr` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `atk_svr_normal` (`atk_svr`) USING BTREE,
  KEY `def_svr_normal` (`def_svr`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


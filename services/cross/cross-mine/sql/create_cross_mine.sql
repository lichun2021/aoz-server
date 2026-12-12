CREATE TABLE `cross_mine_game_group_mapping` (
  `game_server_id` int(11) NOT NULL,
  `group_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`game_server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_group_config` (
  `group_id` int(11) NOT NULL,
  `mine_server_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_node` (
  `id` bigint(20) NOT NULL,
  `group_id` int(11) DEFAULT NULL,
  `region_id` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `node_index` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `protect_time` bigint(20) DEFAULT NULL,
  `finish_time` bigint(20) DEFAULT NULL,
  `robbed_resource` int(11) DEFAULT NULL,
  `soldiers` varchar(2000) DEFAULT NULL,
  `power` bigint(20) DEFAULT NULL,
  `pop` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_server_config` (
  `id` bigint(20) NOT NULL,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_user_battle` (
  `user_id` bigint(20) NOT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `defence_record` varchar(10000) DEFAULT NULL,
  `refresh_time` bigint(20) DEFAULT NULL,
  `history_record` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_server_msg_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `msg_uuid` varchar(100) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `server_id` bigint(20) DEFAULT NULL,
  `status` tinyint(4) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `response_time` bigint(20) DEFAULT NULL,
  `retry_count` int(11) DEFAULT NULL,
  `next_retry_time` bigint(20) DEFAULT NULL,
  `msg_class_name` varchar(200) DEFAULT NULL,
  `msg_data` varbinary(5000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `msg` (`msg_uuid`),
  KEY `status` (`status`,`server_id`,`next_retry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_farm_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `farm_count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `create_time` (`create_time`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_battle_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attack_user_id` bigint(20) DEFAULT NULL,
  `attack_server_id` int(11) DEFAULT NULL,
  `defence_user_id` bigint(20) DEFAULT NULL,
  `defence_server_id` int(11) DEFAULT NULL,
  `battle_type` varchar(100) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `attack_win` tinyint(4) DEFAULT NULL,
  `rob_count` int(11) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `create_time` (`create_time`),
  KEY `attack_user_id` (`attack_user_id`),
  KEY `defence_user_id` (`defence_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `maintaince_event` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` bigint(20) DEFAULT NULL,
  `finish_time` bigint(20) DEFAULT NULL,
  `harvest_farm` tinyint(4) DEFAULT NULL,
  `harvest_time` bigint(20) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `event_type` int(11) DEFAULT NULL,
  `valid` tinyint(4) DEFAULT NULL,
  `mine_server_id` int(11) DEFAULT NULL,  
  PRIMARY KEY (`id`),
  KEY `start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `system_conf` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `long_value1` bigint(20) DEFAULT NULL,
  `int_value1` int(11) DEFAULT NULL,
  `string_value1` varchar(1000) DEFAULT NULL,
  `text_value1` text,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name_UNIQUE` (`name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `system_conf` (`name`, `int_value1`) VALUES ('maintaince_day', '4');

CREATE TABLE `cross_mine_alliance` (
  `alliance_id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `short_name` varchar(1000) DEFAULT NULL,
  `server_id` int(10) NOT NULL,
  `update_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`alliance_id`),
  KEY `update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_user_base` (
  `user_id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `sys_icon` bigint(20) NOT NULL DEFAULT '0',
  `cus_icon` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `update_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_user_effect` (
  `user_id` bigint(20) NOT NULL,
  `effects` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



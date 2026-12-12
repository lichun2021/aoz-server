CREATE TABLE `advertiser_idfa` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `source` varchar(100) NOT NULL,
  `idfa` varchar(80) NOT NULL,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `create_ip` varchar(45) DEFAULT NULL,
  `create_time` int(11) DEFAULT NULL,
  `bind_time` int(11) DEFAULT NULL,
  `app_id` varchar(45) DEFAULT NULL,
  `device_id` varchar(100) DEFAULT NULL,
  `mac` varchar(100) DEFAULT NULL,
  `status` int(11) DEFAULT '0',
  `pb_url` varchar(500) DEFAULT NULL,
  `encode_idfa` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `INDEX` (`source`,`idfa`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `short_name` varchar(45) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `bind_server` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `server_id` int(11) DEFAULT '0',
  `client_version` varchar(100) DEFAULT NULL,
  `bundle_type` varchar(100) DEFAULT NULL,
  `channel` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `block_name` (
  `name` varchar(200) NOT NULL,
  PRIMARY KEY (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `bundle_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `base_version` varchar(100) DEFAULT NULL,
  `bundle_url` varchar(100) DEFAULT NULL,
  `bundle_version` int(11) DEFAULT '0',
  `channel_set` varchar(1000) DEFAULT NULL,
  `server_ids` varchar(1000) DEFAULT NULL,
  `country_code` varchar(45) DEFAULT NULL,
  `bundle_group` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `channel` (
  `channel_name` varchar(100) NOT NULL,
  `channel_display_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`channel_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `channel_group_conf` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `group` int(11) NOT NULL,
  `channel_set` varchar(300) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cn_group_country` (
  `country_code` varchar(45) NOT NULL,
  PRIMARY KEY (`country_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `country_proxy` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `ip` varchar(45) DEFAULT NULL,
  `base_port` int(11) DEFAULT NULL,
  `country_code` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `host_info` (
  `id` varchar(45) NOT NULL,
  `ip` varchar(45) NOT NULL,
  `tcp_port` int(11) DEFAULT NULL,
  `http_port` int(11) DEFAULT NULL,
  `internal_ip` varchar(45) DEFAULT NULL,
  `proxy_ip` varchar(45) DEFAULT NULL,
  `proxy_tcp_port` int(11) DEFAULT NULL,
  `proxy_http_port` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `ip_count` (
  `ip` varchar(100) DEFAULT NULL,
  `time` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `ip_country_code` varchar(100) DEFAULT NULL,
  KEY `ip` (`ip`),
  KEY `user_id` (`user_id`),
  KEY `time` (`time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `push_token` (
  `user_id` bigint(20) NOT NULL,
  `apn_token` varchar(500) DEFAULT NULL,
  `gcm_token` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `at` (`apn_token`(255)),
  KEY `gt` (`gcm_token`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `server_info` (
  `id` int(11) NOT NULL,
  `host_id` varchar(45) NOT NULL,
  `name` varchar(45) NOT NULL,
  `status` int(11) NOT NULL DEFAULT '0',
  `user_count` int(11) NOT NULL DEFAULT '0',
  `zone_id` int(11) NOT NULL,
  `king_name` varchar(45) DEFAULT NULL,
  `kingdom_flag` int(11) DEFAULT '0',
  `kingdom_name` varchar(45) DEFAULT NULL,
  `kingdom_icon` int(11) DEFAULT '0',
  `kingdom_queen` tinyint(1) DEFAULT '0',
  `is_cn_group` tinyint(1) DEFAULT '0',
  `occupied_server` int(11) DEFAULT '0',
  `suggest` tinyint(1) DEFAULT '0',
  `bundle_group` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `system_config` (
  `name` varchar(100) NOT NULL,
  `value` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `taiqi_user` (
  `taiqi_user_id` varchar(200) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`taiqi_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `upgrade_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `min_version` varchar(100) DEFAULT NULL,
  `current_version` varchar(100) DEFAULT NULL,
  `url` varchar(100) DEFAULT NULL,
  `channel` varchar(100) DEFAULT NULL,
  `language` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_account` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `auth_key` varchar(45) DEFAULT NULL,
  `name` varchar(45) DEFAULT NULL,
  `server_id` int(11) DEFAULT '1',
  `device_id` varchar(45) DEFAULT NULL,
  `system_icon` bigint(20) DEFAULT '1',
  `custom_icon` bigint(20) DEFAULT '-1',
  `alliance_id` bigint(20) DEFAULT '0',
  `channel` varchar(45) DEFAULT NULL,
  `register_device_id` varchar(45) DEFAULT NULL,
  `register_time` bigint(20) DEFAULT NULL,
  `last_login_time` bigint(20) DEFAULT NULL,
  `user_accountcol` varchar(45) DEFAULT NULL,
  `ch_uid` varchar(100) DEFAULT NULL,
  `country_code` varchar(50) DEFAULT NULL,
  `bind_channel` varchar(60) DEFAULT NULL,
  `city_level` int(11) DEFAULT '0',
  `review_pop` tinyint(1) DEFAULT '0',
  `language` int(11) DEFAULT '0',
  `register_channel` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  UNIQUE KEY `auth_key_UNIQUE` (`auth_key`),
  UNIQUE KEY `name_UNIQUE` (`name`),
  KEY `auth_key` (`auth_key`),
  KEY `name` (`name`),
  KEY `device_id` (`device_id`),
  KEY `ch_uid` (`ch_uid`),
  KEY `channel` (`channel`),
  KEY `r_ch` (`register_channel`)
) ENGINE=InnoDB AUTO_INCREMENT=90058 DEFAULT CHARSET=utf8;


CREATE TABLE `user_bind_idcard` (
  `user_id` bigint(20) NOT NULL,
  `name` varchar(45) DEFAULT NULL,
  `num` varchar(100) NOT NULL,
  `device_id` varchar(45) NOT NULL,
  PRIMARY KEY (`user_id`),
  KEY `num` (`num`),
  KEY `did` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_game_point` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `value` varchar(45) NOT NULL,
  `time` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_idfa` (
  `user_id` bigint(20) NOT NULL,
  `idfa` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `idfa` (`idfa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `whitelist` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `device_id` varchar(100) DEFAULT NULL,
  `ip` varchar(45) DEFAULT NULL,
  `name` varchar(45) DEFAULT NULL,
  `audit` int(11) DEFAULT '0',
  `status` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8;

CREATE TABLE `whitelist_ip` (
  `ip` varchar(50) DEFAULT NULL,
  UNIQUE KEY `ip_UNIQUE` (`ip`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `zone_config` (
  `auto_id` int(11) NOT NULL AUTO_INCREMENT,
  `id` int(11) NOT NULL,
  `name` varchar(100) DEFAULT NULL,
  `channel_set` varchar(1000) DEFAULT NULL,
  `base_version` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`auto_id`),
  KEY `id` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `user_bind_channel` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `channel` varchar(100) DEFAULT NULL,
  `ch_uid` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`),
  KEY `ch` (`channel`),
  KEY `cid` (`ch_uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `person_proxy` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `country_code` varchar(45) DEFAULT NULL,
  `proxy_ip` varchar(200) DEFAULT NULL,
  `base_port` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `host_custom_proxy` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `host_id` varchar(45) DEFAULT NULL,
  `country_code` varchar(45) DEFAULT NULL,
  `proxy_ip` varchar(200) DEFAULT NULL,
  `base_port` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `host_country` (`host_id`,`country_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `ipv6_user` (
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `newly_increased_user` (
  `user_id` bigint(20) NOT NULL,
  `register_channel` varchar(45) DEFAULT NULL,
  `register_time` bigint(20) DEFAULT NULL,
  `gs_create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `register_channel` (`register_channel`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `alliance_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `short_name` varchar(45) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=503 DEFAULT CHARSET=utf8;

CREATE TABLE `bundle_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `base_version` varchar(100) DEFAULT NULL,
  `bundle_url` varchar(100) DEFAULT NULL,
  `bundle_version` int(11) DEFAULT '0',
  `channel_set` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;


CREATE TABLE `channel` (
  `channel_name` varchar(100) NOT NULL,
  `channel_display_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`channel_name`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8;

CREATE TABLE `con_test` (
  `a` char(1) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

CREATE TABLE `host_info` (
  `id` varchar(45) NOT NULL,
  `ip` varchar(45) NOT NULL,
  `tcp_port` int(11) DEFAULT NULL,
  `http_port` int(11) DEFAULT NULL,
  `internal_ip` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `mail_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `type` tinyint(1) NOT NULL,
  `gid` int(11) NOT NULL,
  `level` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `user_id` (`user_id`),
  KEY `mail_id` (`mail_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

CREATE TABLE `server_info` (
  `id` int(11) NOT NULL,
  `host_id` varchar(45) NOT NULL,
  `name` varchar(45) NOT NULL,
  `status` int(11) NOT NULL DEFAULT '0',
  `user_count` int(11) NOT NULL DEFAULT '0',
  `zone_id` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `success_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(11) DEFAULT NULL,
  `payment_channel` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `source_order_id` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `game_order_id` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `amount` float DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `mojo` int(11) DEFAULT NULL,
  `free_mojo` int(11) DEFAULT NULL,
  `total_mojo` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `user_name` varchar(45) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `city_level` int(11) DEFAULT NULL,
  `country_code` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `user_channel` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `rewards` varchar(500) CHARACTER SET latin1 DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `source` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `total_free_mojo` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM  DEFAULT CHARSET=utf8;

CREATE TABLE `upgrade_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `min_version` varchar(100) DEFAULT NULL,
  `current_version` varchar(100) DEFAULT NULL,
  `url` varchar(100) DEFAULT NULL,
  `channel` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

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
  KEY `auth_key` (`auth_key`),
  KEY `name` (`name`),
  KEY `device_id` (`device_id`),
  KEY `ch_uid` (`ch_uid`),
  KEY `channel` (`channel`),
  KEY `r_ch` (`register_channel`)
) ENGINE=InnoDB AUTO_INCREMENT=90058 DEFAULT CHARSET=utf8;

CREATE TABLE `whitelist_ip` (
  `ip` varchar(50) NOT NULL,
  PRIMARY KEY (`ip`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `zone_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `channel_set` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

CREATE TABLE `bind_server` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
   `server_id` int(11) DEFAULT '0',
  `client_version` varchar(100) DEFAULT NULL,
  `bundle_type` varchar(100) DEFAULT NULL, 
  `channel` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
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

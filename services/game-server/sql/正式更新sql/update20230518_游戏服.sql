CREATE TABLE `user_device` (
  `user_id` bigint(20) NOT NULL,
  `register_device` varchar(2000) DEFAULT NULL,
  `current_device` varchar(2000) DEFAULT NULL,
  `last_time` bigint(20) DEFAULT '0',
  `trust` tinyint(1) DEFAULT '0',
  `trust_device` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_device_pool` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `trust_device` varchar(2000) DEFAULT NULL,
  `trust_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `user_device_xp` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `device_id` varchar(2000) DEFAULT NULL,
  `xp` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_device_xp_troop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `device_id` varchar(2000) DEFAULT NULL,
  `troop_id` bigint(20) NOT NULL DEFAULT '0',
  `xp` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_city_code` (
  `user_id` bigint(20) NOT NULL,
  `register_city_code` varchar(500) DEFAULT NULL,
  `register_city` varchar(500) DEFAULT NULL,
  `current_city_code` varchar(500) DEFAULT NULL,
  `current_city` varchar(500) DEFAULT NULL,
  `current_ip` varchar(500) DEFAULT NULL,
  `last_time` bigint(20) DEFAULT '0',
  `trust_city_code` varchar(500) DEFAULT NULL,
  `trust_city` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_city_code_pool` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `trust_city_code` varchar(500) DEFAULT NULL,
  `trust_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `user_city_code_xp` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `city_code` varchar(500) DEFAULT NULL,
  `xp` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_city_code_xp_troop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `city_code` varchar(500) DEFAULT NULL,
  `troop_id` bigint(20) NOT NULL DEFAULT '0',
  `xp` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

alter table payment_exception_order
    add purchase_time bigint null;

alter table payment_exception_order
    add exception_type int default 0 null;
CREATE TABLE `user_open_function` (
  `user_id` bigint(20) unsigned NOT NULL,
  `steps` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `vice_city_chief` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) NOT NULL,
  `chief_id` bigint(20) NOT NULL,
  `chief_name` varchar(255) DEFAULT '',
  `chief_time` int(11) DEFAULT '0',
  `packages` varchar(1000) NOT NULL DEFAULT '',
  `start_time` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `city_gid` bigint(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `vicecity_package_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  `use_time` int(11) NOT NULL DEFAULT '0',
  `chief_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_vicecity_gift` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `chief_id` bigint(255) DEFAULT NULL,
  `chief_name` varchar(255) NOT NULL DEFAULT '',
  `gift_gid` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
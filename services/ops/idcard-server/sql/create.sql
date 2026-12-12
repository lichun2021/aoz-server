CREATE TABLE `identity_auth` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `game` varchar(45) DEFAULT NULL,
  `name` varchar(45) DEFAULT NULL,
  `num` varchar(100) NOT NULL,
  `device_id` varchar(45) NOT NULL,
  `pi` varchar(45) DEFAULT '',
  `bind_time` bigint(20) DEFAULT '0',
  `bind_count` int(11) DEFAULT '0',
  `bind_server_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `game` (`game`),
  KEY `name` (`name`),
  KEY `num` (`num`),
  KEY `did` (`device_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `system_config` (
  `name` varchar(100) NOT NULL,
  `value` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
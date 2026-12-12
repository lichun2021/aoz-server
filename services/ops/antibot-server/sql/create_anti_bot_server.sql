CREATE TABLE `bot_detect_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `register_channel` varchar(100) DEFAULT NULL,
  `register_time` bigint(20) DEFAULT NULL,
  `register_ip` varchar(100) DEFAULT NULL,
  `register_ip_country` varchar(100) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `message` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `system_conf` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `long_value1` bigint(20) DEFAULT NULL,
  `int_value1` int(11) DEFAULT NULL,
  `string_value1` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name_UNIQUE` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


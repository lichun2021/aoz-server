CREATE TABLE `system_conf` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `server_id` int(11) DEFAULT NULL,
  `name` varchar(100) DEFAULT NULL,
  `long_value1` bigint(20) DEFAULT NULL,
  `int_value1` int(11) DEFAULT NULL,
  `string_value1` varchar(1000) DEFAULT NULL,
  `text_value1` text,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name_UNIQUE` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

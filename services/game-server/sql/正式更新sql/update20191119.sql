
CREATE TABLE `alliance_marchspeed_package` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `message` varchar(500) DEFAULT NULL,
  `chat_id` bigint(20) DEFAULT NULL,
  `package_gid` int(11) DEFAULT NULL,
  `package_level` int(11) DEFAULT NULL,
  `left_count` int(11) DEFAULT NULL,
  `data` varchar(5000) DEFAULT NULL,
  `invalid` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `finish_time` (`finish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `browse_package_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `act_type` int(11) DEFAULT NULL,
  `active` int(11) DEFAULT NULL,
  `now_time` bigint(20) DEFAULT NULL,
  `open_time` int(11) DEFAULT NULL,
  `close_time` int(11) DEFAULT NULL,
  `data_time` int(11) DEFAULT NULL,
  `times` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


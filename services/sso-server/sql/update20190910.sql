CREATE TABLE `user_increased_channel` (
  `user_id` bigint(20) NOT NULL,
  `register_channel` varchar(45) DEFAULT NULL,
  `register_time` bigint(20) DEFAULT NULL,
  `gs_channel` varchar(45) DEFAULT NULL,
  `gs_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `register_channel` (`register_channel`),
  KEY `gs_channel` (`gs_channel`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

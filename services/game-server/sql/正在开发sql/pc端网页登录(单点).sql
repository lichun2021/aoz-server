CREATE TABLE `user_pc_token` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `channel` varchar(20) DEFAULT NULL,
  `token` varchar(1000) DEFAULT NULL,
  `expire_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_channel_index` (`user_id`,`channel`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
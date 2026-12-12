CREATE TABLE `operate_alliance_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `alliance_rank` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `client_error` ADD INDEX `t` (`time` DESC) , ALGORITHM=INPLACE, LOCK=NONE;


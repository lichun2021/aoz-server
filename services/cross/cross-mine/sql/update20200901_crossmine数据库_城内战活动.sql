CREATE TABLE `incity_war_global_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `user_name` varchar(100) DEFAULT NULL,
  `server_id` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `alliance_short_name` varchar(100) DEFAULT NULL,
  `fight_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`),
  KEY `score` (`activity_id`,`group_id`,`score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

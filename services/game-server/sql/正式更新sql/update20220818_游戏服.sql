CREATE TABLE `three_kingdom_inspire_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `timestamp` int(11) DEFAULT NULL,
  `alli_name` varchar(100) DEFAULT NULL,
  `user_name` varchar(100) DEFAULT NULL,
  `inspire_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_alli_id` (`act_id`,`timestamp`,`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_laba_activity_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `reward_time` int(10) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `level` int(10) DEFAULT '0',
  `count` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

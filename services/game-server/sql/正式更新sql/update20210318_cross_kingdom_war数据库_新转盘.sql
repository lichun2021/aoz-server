CREATE TABLE `cross_new_lottery_rank` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT '0',
  `server_id` int DEFAULT '0',
  `group_id` int DEFAULT '0' COMMENT '跨服分组的组id',
  `activity_id` bigint DEFAULT '0',
  `name` varchar(100) DEFAULT '' ,
  `alliance_short_name` varchar(20) DEFAULT '',
  `total_times` int DEFAULT '0' COMMENT '抽奖的次数',
  `last_big_reward_time` bigint DEFAULT '0' COMMENT '最近一次抽到大奖的时间戳，没有抽到就为0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
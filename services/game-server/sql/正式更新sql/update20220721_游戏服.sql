CREATE TABLE `user_mini_game` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `lv_star` varchar(2000) DEFAULT NULL,
  `game_type` int(11) DEFAULT '0',
  `reward_task` varchar(500) DEFAULT '',
  `fight_lv_id` int(11) DEFAULT 0,
  `fight_time` int(11) DEFAULT 0,
  `game_key` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_mine_game_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `uid` bigint(20) unsigned NOT NULL,
  `date_id` int(10) unsigned NOT NULL,
  `last_time` int(10) unsigned NOT NULL,
  `city_level` int(10) unsigned NOT NULL,
  `lv_id` int(10) unsigned NOT NULL,
  `victory` tinyint(4) unsigned NOT NULL,
  `star` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
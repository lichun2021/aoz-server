CREATE TABLE `user_new_mini_game` (
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `finished_task` varchar(1000) DEFAULT '',
  `passed_task` varchar(1000) DEFAULT '',
  `rewarded_task` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
CREATE TABLE `user_unrivaled_talent` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `levels` varchar(200) DEFAULT NULL,
  `complete` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_hero` (
  `user_id` bigint(20) NOT NULL,
  `hero_gid` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_challenge` (
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `finished_task` varchar(1000) DEFAULT '',
  `passed_task` varchar(1000) DEFAULT '',
  `rewarded_task` varchar(1000) DEFAULT '',
  `talent_point` int(11) DEFAULT '0',
  `group_rewarded` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
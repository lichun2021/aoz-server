CREATE TABLE `space_war_hospital` (
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `dead_map` varchar(2000) DEFAULT NULL,
  `rewarded` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='时空医院';
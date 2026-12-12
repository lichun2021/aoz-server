CREATE TABLE `catch_fish_act` (
  `act_id` BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
  `start_time` BIGINT(20) DEFAULT '0' COMMENT '开始时间',
  `end_time` BIGINT(20) DEFAULT '0' COMMENT '结束时间',
  PRIMARY KEY (`act_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8;
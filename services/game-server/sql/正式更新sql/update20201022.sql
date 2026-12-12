ALTER TABLE `user_incity_war_activity`
ADD COLUMN `cur_stage` int(11) NULL COMMENT '当前数据对于的战斗的怪物难度，1：血腥尸潮，2：至暗时刻' AFTER `refund_count`;

ALTER TABLE `user_incity_war_activity_battlelog`
ADD COLUMN `cur_stage` int(11) NULL COMMENT '当前战斗对应的难度级别，1：血腥尸潮，2：至暗时刻' AFTER `cost_time`;

CREATE TABLE `operation_daily_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0' comment  '玩家id',
  `uid` bigint(20) NOT NULL DEFAULT '0' comment  '玩家id',
  `date_id` int(11) DEFAULT '0' comment  '时间',
  `ind` int(11) DEFAULT '0' comment  'index',
  `target_count` int(11) DEFAULT '0' comment  '目标数量',
  `finish_times` int(11) DEFAULT '0' comment  '完成数量',
  `score` int(11) DEFAULT '0' comment  '积分',
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `operation_daily_task_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0' comment  '玩家id',
  `uid` bigint(20) NOT NULL DEFAULT '0' comment  '玩家id',
  `date_id` int(11) DEFAULT '0' comment  '时间自然日',
  `index_list` varchar(1000) DEFAULT '' comment  '已领取奖励索引',
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;
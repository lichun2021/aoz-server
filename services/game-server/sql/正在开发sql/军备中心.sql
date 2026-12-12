CREATE TABLE `armament` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT '0',
  `type` int(11) DEFAULT '0' COMMENT '军备类型',
  `rank_` int(11) DEFAULT '0' COMMENT '品质',
  `count` int(11) DEFAULT '0' COMMENT '数量',
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_id` (`user_id`,`gid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `armament_slot` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT '0',
  `type` int(11) DEFAULT '0' COMMENT '军备类型',
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_id` (`user_id`,`type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `armament_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT '0',
  `type` int(11) DEFAULT '0' COMMENT '军备技能类型',
  `level` int(11) DEFAULT '0' COMMENT '军备技能等级',
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_id` (`user_id`,`gid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_power_stat`
ADD COLUMN `armament` int(11) DEFAULT '0' COMMENT '军备战斗力';


CREATE TABLE `armament_counter` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `armament_box_count` int(11) DEFAULT '0' COMMENT '军备类型',
  `armament_counts` varchar(2000) DEFAULT '' COMMENT '每个金色军备获得次数',
  `slots_init` int(11) DEFAULT '0' COMMENT '军备槽是否初始化',
  `month_count` int(11) DEFAULT '0' COMMENT '每月抽取高级宝箱积累次数',
  `month_can_reward` int(11) DEFAULT '0' COMMENT '每月可领取金色装备次数',
  `last_use_box_time` int(11) DEFAULT '0' COMMENT '上次抽取高级宝箱时间',
   PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `armament_achievement` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT '0',
  `condition_type` int(11) DEFAULT '0' COMMENT '成就类型 1是收集类型，2是战力类型',
  `condition_` varchar(2000) DEFAULT '' COMMENT '已经收集的军备gid',
  `power` int(11) DEFAULT '0' COMMENT '战力',
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_id` (`user_id`,`gid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_armament_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `operate_time` bigint(20) NOT NULL DEFAULT '0',
  `operate_type` bigint(20) NOT NULL DEFAULT '0' COMMENT '1:抽箱子 2 ：升级技能 3：达成成就 ',
  `box_gid` int(11) DEFAULT '0' COMMENT '使用箱子的gid',
  `box_count` int(11) DEFAULT '0' COMMENT '使用箱子数量',
  `skill_gid` int(11) DEFAULT '0' COMMENT '升级技能gid',
  `skill_type` int(11) DEFAULT '0' COMMENT '升级技能type',
  `skill_sort` int(11) DEFAULT '0' COMMENT '升级技能sort',
  `skill_level` int(11) DEFAULT '0' COMMENT '升级后技能等级',
  `achieve_gid` int(11) DEFAULT '0' COMMENT '达成成就gid',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
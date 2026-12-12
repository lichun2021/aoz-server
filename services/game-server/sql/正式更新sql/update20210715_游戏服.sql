ALTER TABLE `user_info_ext`
ADD COLUMN `minimap_guide`  tinyint(4) NOT NULL DEFAULT 0 COMMENT '小地图触发引导' AFTER `titan_skin_popup_rewarded`;

ALTER TABLE `operate_power_log`
ADD COLUMN `zombie_gene`  bigint(20) NULL DEFAULT 0 AFTER `hero`;

CREATE TABLE `operate_zombie_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `health` int(11) DEFAULT '0',
  `intimacy` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_bounty_prob_decay` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL DEFAULT '0',
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `task_type` varchar(100) NOT NULL DEFAULT '0' COMMENT '活动类型',
  `request_count` int NOT NULL DEFAULT '0' COMMENT '该请求的次数',
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='联盟赏金活动, 用户数据';
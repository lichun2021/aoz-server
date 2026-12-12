
CREATE TABLE `user_unrivaled_monthly_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `accumulate_score` int(11) DEFAULT NULL,
  `rank_score` int(11) DEFAULT NULL,
  `last_score` int(11) DEFAULT 0,
  `battle_count` int(11) DEFAULT NULL,
  `buy_count` int(11) DEFAULT NULL,
  `last_refresh_time` bigint(20) DEFAULT NULL,
  `accumulate_reward_level` varchar(1000) DEFAULT NULL,
  `pay_count` varchar(1000) DEFAULT NULL,
  `buy_item_gold_count` varchar(1000) DEFAULT NULL,
  `in_level` tinyint(4) DEFAULT 0,
  `level_id` int(11) DEFAULT NULL,
  `init_item` varchar(1000) DEFAULT NULL,
  `my_key` varchar(1000) DEFAULT NULL,
  `finish` tinyint(4) DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_monthly_activity_crew` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `hero1_gid` int(11) DEFAULT NULL,
  `hero2_gid` int(11) DEFAULT NULL,
  `hero3_gid` int(11) DEFAULT NULL,
  `hero4_gid` int(11) DEFAULT NULL,
  `hero2_unlock` tinyint(4) DEFAULT NULL,
  `enhance_level` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_monthly_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `type` int(10) DEFAULT NULL,
  `enter_time` bigint(20) NOT NULL DEFAULT 0,
  `params1` bigint(20) NOT NULL DEFAULT 0,
  `params2` bigint(20) NOT NULL DEFAULT 0,
  `params3` bigint(20) NOT NULL DEFAULT 0,
  `params4` bigint(20) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `activity_type` (`activity_id`,`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `unrivaled_monthly_mail` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `item_gid` varchar(1000) NOT NULL COMMENT '道具信息',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `unrivaled_monthly_activity_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(10) DEFAULT NULL,
  `level` int(10) DEFAULT NULL,
  `count` int(10) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `topic_info` ADD `unrivaled_monthly_score` int(11) DEFAULT 0 AFTER `sur_share_id`;
ALTER TABLE `alliance_chat` ADD `unrivaled_monthly_score` int(11) DEFAULT 0 AFTER `sur_share_id`;
ALTER TABLE `user_info_ext` ADD unrivaled_monthly_activity_guide int(11) DEFAULT 0 After `survival_alli_node_id`;


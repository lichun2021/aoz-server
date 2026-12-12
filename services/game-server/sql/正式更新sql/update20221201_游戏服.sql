CREATE TABLE `user_maincity_bp_act_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `paid` tinyint(4) NOT NULL DEFAULT '0',
  `normal_reward_level` int(11) NOT NULL DEFAULT '0',
  `paid_reward_level` int(11) NOT NULL DEFAULT '0',
  `settle_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_maincity_bp` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `title_text` varchar(100) DEFAULT NULL,
  `content_text` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_popularity` (
  `user_id` bigint(20) unsigned NOT NULL,
  `cur_popularity` int(11) unsigned NOT NULL DEFAULT '0' COMMENT '当前声望值对应月度声望',
  `max_popularity` int(11) unsigned NOT NULL DEFAULT '0' COMMENT '年度累计声望值',
  `last_month_clear_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '上次月度声望重置时间',
  `last_year_clear_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '上次年度声望重置时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

Alter table `alliance`
Add COLUMN `last_popularity_month_reward_time` bigint(20) DEFAULT 0 COMMENT '上一次联盟月度声望发奖时间',
Add COLUMN `month_popularity` int(11) DEFAULT 0 COMMENT '联盟月度声望',
Add COLUMN `year_popularity` int(11) DEFAULT 0 COMMENT '联盟年度声望',
ADD COLUMN `flag_buff_icon` VARCHAR(100) NULL DEFAULT NULL AFTER `flag`;

CREATE TABLE `mail_alliance_popularity` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(255) DEFAULT NULL,
  `alliance_short_name` varchar(255) NOT NULL DEFAULT '',
  `alliance_full_name` varchar(255) NOT NULL DEFAULT '',
  `month` int(11) DEFAULT NULL,
  `popularity` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `popularity_change_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `time` bigint(20) DEFAULT NULL,
  `type` int(11) DEFAULT NULL,
  `source` int(11) DEFAULT NULL,
  `month_popularity` int(11) DEFAULT NULL,
  `year_popularity` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


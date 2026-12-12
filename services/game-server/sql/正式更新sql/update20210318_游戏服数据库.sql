CREATE TABLE `user_new_lottery_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT '0',
  `activity_id` bigint DEFAULT '0',
  `enter_time` bigint DEFAULT '0' COMMENT '加入活动的时间戳',
  `total_times` int DEFAULT '0' COMMENT '抽奖的次数',
  `luck_count` int DEFAULT '0' COMMENT '幸运值',
  `box_status` varchar(100) DEFAULT '' COMMENT '宝箱领取状态，0=未满足,1=已满足未领取,2=已领取',
  `unbox` tinyint DEFAULT '0' COMMENT '是否有未拆箱的宝箱，0=不存在,1=存在',
  `daily_free_times` int DEFAULT '0' COMMENT '今日剩余免费次数',
  `last_free_play` bigint DEFAULT '0' COMMENT '最近一次免费抽奖的时间戳，单位毫秒',
  `big_reward_luck` varchar(2000) DEFAULT '' COMMENT '抽到大奖时的幸运值，用于数据统计',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `activity_new_lottery_state` (
  `activity_id` bigint NOT NULL,
  `box_reward_sent` tinyint NOT NULL DEFAULT '0' COMMENT '未领取的宝箱奖励的发送情况，0=未发送，1=已发送',
  `local_rank_sent` tinyint NOT NULL DEFAULT '0' COMMENT '本服的排名奖励发送情况，0=未发送，1=已发送',
  `cross_rank_sent` tinyint NOT NULL DEFAULT '0' COMMENT '跨服的排名奖励发送情况，0=未发送，1=已发送',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_new_lottery_box_reward` (
  `id` bigint unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint NOT NULL COMMENT '玩家id',
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `reward_time` bigint NOT NULL DEFAULT '0' COMMENT '奖励发放时间',
  `box_index` int NOT NULL DEFAULT '0' COMMENT '宝箱的index，0起始',
  `title_str` varchar(1000) DEFAULT '' COMMENT '邮件的标题字符串',
  `content_str` varchar(1000) DEFAULT '' COMMENT '邮件的内容字符串',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_new_lottery_rank_reward` (
  `id` bigint unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint NOT NULL COMMENT '玩家id',
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `reward_time` bigint NOT NULL DEFAULT '0' COMMENT '奖励发放时间',
  `category` int NOT NULL DEFAULT '0' COMMENT '排行榜类型，0=本服，1=跨服',
  `board_rank` int NOT NULL DEFAULT '0' COMMENT '排行榜上的排名，1起始',
  `title_str` varchar(1000) DEFAULT '' COMMENT '邮件的标题字符串',
  `content_str` varchar(1000) DEFAULT '' COMMENT '邮件的内容字符串',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

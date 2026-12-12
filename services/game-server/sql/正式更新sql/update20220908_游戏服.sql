CREATE TABLE `user_catch_fish_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
  `fish_map` int(11) DEFAULT '0' COMMENT '渔网类型：0普通网，1高级网',
  `score` int(11) DEFAULT '0' COMMENT '捕鱼积分',
  `score_time` bigint(20) DEFAULT '0' COMMENT '积分更新时间',
  `fish_collection` varchar(2000) DEFAULT NULL COMMENT '图鉴',
  `achieve` varchar(2000) DEFAULT NULL COMMENT '成就',
  `achieve_reward` varchar(2000) DEFAULT NULL COMMENT '成就领奖',
  `catch_exp` int(11) DEFAULT '0' COMMENT '捕鱼经验',
  `catch_level` int(11) DEFAULT '0' COMMENT '捕鱼等级',
  `catch_level_reward` varchar(200) DEFAULT NULL COMMENT '捕鱼等级领奖状态',
  `fish` varchar(2000) DEFAULT NULL COMMENT '捕鱼记录，用作保底',
  `catch_fish_count` int(11) DEFAULT '0' COMMENT '捕鱼次数',
  `catch_cnt_total` varchar(100) DEFAULT NULL COMMENT '抽到保底时的次数',
  `steal_map` int(11) DEFAULT '0' COMMENT '偷鱼的捞网剩余数量',
  `steal_fish` varchar(2000) DEFAULT NULL COMMENT '偷鱼的记录',
  `tips` varchar(2000) DEFAULT NULL COMMENT '红点提示',
  `steal_refresh` int(11) DEFAULT '0' COMMENT '偷鱼每日的刷新次数',
  `steal_refresh_time` bigint(20) DEFAULT '0' COMMENT '偷鱼每日刷新重置时间',
  `daily_first_login` bigint(20) DEFAULT '0' COMMENT '每日首次登录时间',
  `steal_target` varchar(200) DEFAULT NULL COMMENT '偷鱼榜单上的玩家ID(同一服务器分组)',
  `mail_type` varchar(100) DEFAULT '0' COMMENT '发邮件标记',
  `guide` varchar(100) DEFAULT NULL COMMENT '活动内的引导(按类型逗号分隔)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_aid` (`user_id`,`activity_id`) USING BTREE,
  KEY `idx_act_score` (`activity_id`,`score`)
) ENGINE=InnoDB AUTO_INCREMENT=1736 DEFAULT CHARSET=utf8 COMMENT='捕鱼活动';

CREATE TABLE `user_catch_fish_act_steal` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
  `steal_user_id` bigint(20) DEFAULT '0' COMMENT '偷鱼的玩家',
  `steal_name` varchar(200) DEFAULT NULL COMMENT '偷鱼玩家的角色名',
  `steal_alli_short_name` varchar(200) DEFAULT NULL COMMENT '偷鱼玩家的联盟缩写名',
  `steal_alli_name` varchar(200) DEFAULT NULL COMMENT '偷鱼玩家的联盟',
  `steal_server_id` int(11) DEFAULT '0' COMMENT '偷鱼玩家的服务器',
  `score` int(11) DEFAULT '0' COMMENT '被偷的积分',
  `fish_num` int(11) DEFAULT '0' COMMENT '被偷鱼的数量',
  `steal_time` bigint(20) DEFAULT '0' COMMENT '被偷鱼的时间',
  PRIMARY KEY (`id`),
  KEY `idx_u_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1421 DEFAULT CHARSET=utf8 COMMENT='捕鱼活动被偷鱼的记录';

CREATE TABLE `mail_catch_fish_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `send_time` int(10) NOT NULL DEFAULT '0',
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8249426 DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_user_shop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT NULL,
  `buy_count` varchar(500) DEFAULT NULL,
  `page_show` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_user_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `page_reward` varchar(50) DEFAULT NULL,
  `tasks` varchar(2000) DEFAULT NULL,
  `task_reward` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_build_activity` (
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
  `notice_type` int(5) DEFAULT '0',
  `rank_index` int(11) DEFAULT '0',
  `title_text` varchar(100) DEFAULT NULL,
  `content_text` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_user_build_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `token` varchar(50) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `log_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_token` (`user_id`,`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

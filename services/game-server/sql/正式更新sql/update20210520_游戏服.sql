CREATE TABLE `user_alliance_bounty` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '联盟id',
  `alli_bound_status` int(11) NOT NULL DEFAULT '0' COMMENT '联盟的绑定状态，0=正常绑定  1=没有联盟  2=身处活动绑定之外的盟',
  `bounty_total` int(11) NOT NULL DEFAULT '0' COMMENT '贡献的全部联盟赏金',
  `bounty_mojo` int(11) NOT NULL DEFAULT '0' COMMENT '花费黄金购买的赏金',
  `buy_advanced_reward` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否购买了进阶奖励',

  `daily_mission_remain` int(11) NOT NULL DEFAULT '0' COMMENT '今日剩余的任务次数，包括免费的和付费的',
  `last_update_mission_remain` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次自动刷新每日任务次数，单位秒',
  `buy_mission_count` int(11) NOT NULL DEFAULT '0' COMMENT '今日用黄金购买每日任务次数',
  `last_update_buy_mission_count` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次购买任务次数的时间戳，单位秒',
  `refresh_mission_count` int(11) NOT NULL DEFAULT '0' COMMENT '今日用黄金刷新任务的次数',
  `last_update_refresh_mission_count` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次用黄金刷新任务次数的时间戳，单位秒',
  `board_missions` varchar(600) NOT NULL DEFAULT '' COMMENT '当前展示的任务，逗号分隔',
  `last_update_mission_board` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次自动更新榜上任务的时间戳，单位秒',
  
  `current_mission` varchar(100) NOT NULL DEFAULT '' COMMENT '当前领取的任务',
  `current_value` int(11) NOT NULL DEFAULT '0' COMMENT '当前任务的数值',
  `current_status` int(11) NOT NULL DEFAULT '0' COMMENT '当亲任务的状态',
  `mission_deadline` int(11) NOT NULL DEFAULT '0' COMMENT '当前任务的截止时间戳，单位秒',
  `mission_accepted` int(11) NOT NULL DEFAULT '0' COMMENT '接取任务的数量',
  `mission_completed` int(11) NOT NULL DEFAULT '0' COMMENT '完成任务的数量',
  `mission_overtime` int(11) NOT NULL DEFAULT '0' COMMENT '逾期任务的数量',
  `mission_waived` int(11) NOT NULL DEFAULT '0' COMMENT '放弃任务的数量',
  `free_rewards` varchar(500) NOT NULL DEFAULT '' COMMENT '免费的活动奖励，0=未满足，1=可领取，2=已领取',
  `paid_rewards` varchar(500) NOT NULL DEFAULT '' COMMENT '付费的活动奖励，0=未满足，1=可领取，2=已领取',
  `thumb_from_users` varchar(5000) NOT NULL DEFAULT '' COMMENT '为我点赞的联盟成员id以及时间戳，id和时间戳之间逗号分隔，每对之间分号分隔，时间戳单位秒',
  `thumb_count` int(11) NOT NULL DEFAULT '0' COMMENT '点赞数',
  `guided` tinyint NOT NULL DEFAULT '0' COMMENT '是否进行过新手引导',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='联盟赏金活动, 用户数据';


CREATE TABLE `alliance_bounty_task_statistic` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
	`task_id` varchar(100) NOT NULL DEFAULT '' COMMENT '任务id',
	`task_type_id` varchar(100) NOT NULL DEFAULT '' COMMENT '任务类型id',
	`task_bounty` int NOT NULL DEFAULT '0' COMMENT '任务赏金',
	`task_time` int NOT NULL DEFAULT '0' COMMENT '任务时限，单位秒',
	`task_accepted` int NOT NULL DEFAULT '0' COMMENT '任务接取数',
	`task_completed` int NOT NULL DEFAULT '0' COMMENT '任务完成数',
    PRIMARY KEY (`id`),
	UNIQUE KEY `task_activity` (`task_id`, `activity_id`) USING BTREE,
	KEY `task_type_id` (`task_type_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT '联盟赏金活动, 任务的数据统计';


CREATE TABLE `alliance_bounty_event_status` (
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `begin_time` int(11) NOT NULL DEFAULT '0' COMMENT '活动的开始时间戳，单位秒',
  `end_time` int(11) NOT NULL DEFAULT '0' COMMENT '活动的结束时间戳，单位秒',
  `preview_mail_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '预告邮件的发送情况，0=未发送或活动已过期，1=已发送',
  `personal_reward_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '结束后个人未领奖励的发放情况，0=未发放，1=已发放',
  `alliance_reward_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '结束后联盟竞赛排行奖励的发放情况，0=未发放，1=已发放',
  `star_rank_reward_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '结束后星球排行奖励的发放情况，0=未发放，1=已发放',
  `start_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '活动开启，匹配服务器',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


create table `mail_alliance_bounty_activity` (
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
`title_text_id` varchar(100) NOT NULL DEFAULT '' COMMENT '邮件标题的配置id',
`content_text_id` varchar(100) NOT NULL DEFAULT '' COMMENT '邮件内容的配置id',
`ext_value` int NOT NULL DEFAULT '0' COMMENT '排名邮件中的名次，预告邮件中的人数，个人奖励邮件不使用默认为0',
PRIMARY KEY(`id`),
KEY(`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `zombie_tech`
    ADD COLUMN `gene` int(11) NULL DEFAULT 0 COMMENT '基因当前档次的gid' AFTER `story_step`;

ALTER TABLE `zombie_tech`
    ADD COLUMN `gene_tutorial` int(11) NULL DEFAULT 0 COMMENT '引导进度,可以引导:1,完成引导/没有引导:0' AFTER `gene`;

-- 本sql添加会耗时
ALTER TABLE `user_power_stat`
ADD COLUMN `zombie_gene` int(11) NULL DEFAULT 0 COMMENT '生化基因带来的战力加成值' AFTER `hero`;

ALTER TABLE `alliance` 
ADD COLUMN `ant` INT(11) DEFAULT '0' ;

CREATE TABLE `alliance_chat_audit` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `at_user_id` bigint(20) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `send_time` bigint(20) NOT NULL DEFAULT '0',
  `message` varchar(10000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='联盟聊天审核的缓存';
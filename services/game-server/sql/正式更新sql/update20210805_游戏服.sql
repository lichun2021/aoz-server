CREATE TABLE `user_power_improve_act_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `score` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动总积分',
  `power` bigint(20) NOT NULL DEFAULT '0' COMMENT '战力增长',
  `task_score` varchar(1000) NOT NULL DEFAULT '' COMMENT '任务积分',
  `task_target` varchar(1000) NOT NULL DEFAULT '' COMMENT '目标积分',
  `task_status` varchar(255) NOT NULL DEFAULT '' COMMENT '任务状态 list [0:未领取，1:已领取]',
  `refresh_time` bigint(20) NOT NULL DEFAULT '0',
  `power_record` varchar(1000) NOT NULL DEFAULT '' COMMENT '进入活动时的战力记录，宝宝的经验值和亲密度拆开记',
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`,`activity_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_power_improve_act_info` (
  `activity_id` bigint(20) NOT NULL,
  `owner_id` bigint(20) DEFAULT '0',
  `type` int(11) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `end_view_time` int(11) DEFAULT '0',
  `personal_reward_status` tinyint(1) DEFAULT '0',
  `rank_reward_status` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_open_power_improve` (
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
  `rank` int(11) NOT NULL DEFAULT '0' COMMENT '排名邮件中的名次，个人奖励邮件不使用默认为0',
  `score` bigint(20) NOT NULL DEFAULT '0' COMMENT '排名邮件中的积分，个人奖励邮件不使用',
  `ranks` varchar(3000) NOT NULL DEFAULT '' COMMENT '前10名的json字符串',
  `task_type` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_open_power_improve_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT '0',
  `user_id` bigint(20) DEFAULT '0',
  `type` int(11) DEFAULT '0',
  `target` bigint(20) DEFAULT NULL,
  `time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_power_record` (
  `user_id` bigint(20) unsigned NOT NULL,
  `troop` int(10) NOT NULL DEFAULT '0',
  `building` int(10) unsigned NOT NULL DEFAULT '0',
  `academy_tech` int(10) unsigned NOT NULL DEFAULT '0',
  `defence` int(10) unsigned NOT NULL DEFAULT '0',
  `equip` int(10) NOT NULL DEFAULT '0',
  `pure` int(10) NOT NULL DEFAULT '0',
  `pet` int(11) DEFAULT '0',
  `badge` int(11) DEFAULT '0',
  `hero` int(11) DEFAULT '0',
  `zombie_gene` int(11) DEFAULT '0' COMMENT '生化基因带来的战力加成值',
  `armament` int(11) DEFAULT '0' COMMENT '军备战斗力',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_power_improve_act_rank` 
DROP INDEX `user_activity` ,
ADD UNIQUE INDEX `user_activity` (`user_id`, `activity_id`);

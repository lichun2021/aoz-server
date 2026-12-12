CREATE TABLE `user_incity_war_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL COMMENT '活动id',
  `enter_time` bigint(20) unsigned NOT NULL COMMENT '创建时间',
  `weapon_level` int(11) DEFAULT NULL COMMENT '武器等级',
  `weapon_exp` int(11) DEFAULT NULL COMMENT '武器经验',
  `best_score` int(11) DEFAULT NULL COMMENT '活动最好成绩',
  `today_best_score` int(11) DEFAULT NULL COMMENT '活动当天最好成绩',
  `fight_count` int(11) DEFAULT NULL COMMENT '玩家当天的战斗次数',
  `buy_count` int(11) DEFAULT NULL COMMENT '玩家当天的购买次数',
  `refresh_time` bigint(20) DEFAULT NULL COMMENT '刷新每天数据的时间',
  `daily_reward_time` bigint(20) DEFAULT NULL COMMENT '每天最好成绩邮件时间，固定为第二天的0点',
  `final_reward_time` bigint(20) DEFAULT NULL COMMENT '发送最终奖励的时间',
  `secret_key` varchar(100) DEFAULT NULL COMMENT '战斗之前生成的加密密钥',
  `best_score_time` bigint(20) DEFAULT NULL COMMENT '活动最好成绩的生成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_incity_war_activity` 
ADD COLUMN `enter_city_level` INT NULL COMMENT '参加活动时候的城市等级' AFTER `best_score_time`;


CREATE TABLE `user_incity_war_activity_battlelog` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL COMMENT '活动id',
  `score` int(11) DEFAULT NULL COMMENT '玩家积分',
  `create_time` bigint(20) DEFAULT NULL COMMENT '战斗生成时间',
  `summary` varchar(5000) DEFAULT NULL COMMENT '客户端传过来的战斗相关数据',
  `free_fight` tinyint(4) DEFAULT NULL COMMENT '是否是免费的战斗',
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`,`activity_id`),
  KEY `create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_incity_war_activity_battlelog` 
ADD COLUMN `cost_time` FLOAT NULL COMMENT '战斗持续时间，单位是秒' AFTER `free_fight`;


CREATE TABLE `mail_incity_war_activity_daily_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT '0' COMMENT '玩家积分',
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  `reward_time` bigint(20) NOT NULL COMMENT '获取奖励的时间，第二天的0点',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_incity_war_state` (
  `activity_id` bigint(20) NOT NULL,
  `daily_score_reward_time` bigint(20) DEFAULT NULL COMMENT '已经结算的每天奖励的时间，固定是服务器时间0点',
  `final_rank_time` bigint(20) DEFAULT NULL COMMENT '发送最终奖励的时间',
  `group_id` int(11) DEFAULT NULL COMMENT '本服务器在跨服排名中的分组',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_incity_war_activity_final_rank` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT '0' COMMENT '玩家积分',
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  `user_rank` int(11) NOT NULL COMMENT '玩家排名',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_war_activity_battledata` (
  `user_id` bigint(20) NOT NULL,
  `max_point` int(11) DEFAULT NULL COMMENT '战斗最高积分',
  `data` mediumtext COMMENT '怪物的数据，格式是-10000,time,gid,count,area,gid,count,area,....,-10000,time,gid,count,area....',
  `data_checksum` varchar(200) DEFAULT NULL COMMENT 'data字符串对应的checksum,使用sha256计算',  
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


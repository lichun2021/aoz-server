ALTER TABLE `user_dungeon_explorer_act`
ADD COLUMN `is_send_un_used_item` INT(11) NULL DEFAULT 0 COMMENT '是否领取未耗尽道具' AFTER `fight_final_boss_times`;

CREATE TABLE `mail_dungeon_explorer_unused_item_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `item_num` bigint(20) DEFAULT '0' COMMENT '道具个数',
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='地牢探索未用道具奖励补发邮件';

ALTER TABLE `troop_info` 
ADD COLUMN `used_uranium_monster_item` int(11) default 0;

CREATE TABLE `mail_new_lottery_top10` (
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
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

alter table `alliance_bounty_prob_decay`
add column `decay_type` int NOT NULL DEFAULT 0 COMMENT '任务衰减类型，0=衰减，1=刷新间隔' after `activity_id`,
add column `task_id` varchar(100) DEFAULT '' COMMENT '任务id' after `task_type`,
add column `when_refresh` int DEFAULT 0 COMMENT '目前的手动刷新次数' after `task_type`;
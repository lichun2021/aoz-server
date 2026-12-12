CREATE TABLE `user_battle_pass_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `score` bigint(20) DEFAULT '0',
  `buy_battle_pass` tinyint(4) DEFAULT '0',
  `finish` tinyint(4) DEFAULT '0',
  `finish_tier_reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;


CREATE TABLE `user_battle_pass_task` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `task_index` int(11) DEFAULT NULL,
  `target_count` bigint(20) DEFAULT '0',
  `refresh_time` bigint(20) unsigned NOT NULL,
  `finish` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`user_id`,`activity_id`,`task_index`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_battle_pass_score_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `level` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `buy_score` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_battle_pass_task_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `task_index` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`task_index`,`activity_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_battle_pass_buy_score_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `buy_score` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_battle_pass_task_log` 
ADD COLUMN `score` int(11) DEFAULT '0' AFTER `task_index`;

ALTER TABLE `user_battle_pass_buy_score_log` 
ADD COLUMN `buy_time` int(11) DEFAULT '0' AFTER `buy_score`;

ALTER TABLE user_battle_pass_task_log DROP INDEX `unique`;
CREATE INDEX task_normal ON user_battle_pass_task_log(task_index,activity_id,user_id);

DROP TABLE user_battle_pass_score_log;

CREATE TABLE `activity_battle_pass_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` int(11) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `send_mail` tinyint(4) DEFAULT '0',
  `send_mail_time` int(11) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_battle_pass_activity` 
ADD COLUMN `finish_time` INT NULL DEFAULT 0 AFTER `finish_tier_reward`;

ALTER TABLE `user_info_ext` 
ADD COLUMN `reward_bind_channels` varchar(1000) DEFAULT NULL AFTER `skin_remind`;

ALTER TABLE `zombie_pet` 
ADD COLUMN `change_name_count` int(11) DEFAULT '0' AFTER `total_free_heal_count`;




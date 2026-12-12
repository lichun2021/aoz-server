CREATE TABLE `alliance_daily_big_boss_time` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `owner_id` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`) USING BTREE,
  KEY `start_time` (`start_time`) USING BTREE,
  KEY `end_time` (`end_time`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_daily_big_boss_alli` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` BIGINT(20) NULL DEFAULT 0,
  `looks` LONGTEXT ,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `start_time` (`start_time`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_daily_big_boss_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  `damage` BIGINT(20) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `start_time` (`start_time`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_daily_big_boss` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `rank` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `user_alliance_daily_boss_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `boss_index` int(10) DEFAULT '0',
  `boss_id` int(10) DEFAULT '0',
  `damage_hp` bigint(20) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `attacker_win` tinyint(1) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `alliance_daily_boss_progress`
ADD COLUMN `create_time` int(11) NULL DEFAULT 0 AFTER `final_kill_time`,
ADD COLUMN `fight_count` int(11) NULL AFTER `create_time`;

ALTER TABLE `battle_field_replay_record` 
CHANGE COLUMN `record` `record` VARCHAR(2000) NOT NULL ;

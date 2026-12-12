ALTER TABLE `city_buff`
ADD COLUMN `from_user_name` varchar(100) DEFAULT NUll AFTER `permanent_skin`,
ADD COLUMN `from_alliance_name` varchar(100) DEFAULT NUll AFTER `from_user_name`;

CREATE TABLE `hero_skill_use_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `skill_id` bigint(20) DEFAULT NULL,
  `skill_gid` int(11) DEFAULT NULL,
  `start_time` int(11) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `hero_skill_effect_count_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `skill_gid` int(11) DEFAULT NULL,
  `effect_gid` int(11) DEFAULT NULL,
  `trigger_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE hero_active_skill ADD CONSTRAINT user_gid UNIQUE (user_id,gid);
ALTER TABLE `hero_active_skill` DROP INDEX `user_id` ;

ALTER TABLE `city_buff`
ADD COLUMN `effect_value` int(11) DEFAULT '0';

CREATE TABLE `operate_farm_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(10) DEFAULT '0',
  `x` int(10) DEFAULT '0',
  `y` int(10) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;


CREATE TABLE `operate_upgrade_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(10) DEFAULT '0',
  `build_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_td_endless_score` 
ADD COLUMN `max_score_time` INT(11) NULL DEFAULT 0 AFTER `max_score`,
ADD COLUMN `rank` INT NULL DEFAULT 0 AFTER `max_score_time`,
ADD COLUMN `get_reward` TINYINT NULL DEFAULT 0 AFTER `rank`,
CHANGE COLUMN `week_start_time` `week_start_time` INT(11) NULL DEFAULT 0 ,
CHANGE COLUMN `max_score` `max_score` INT(11) NULL DEFAULT 0 ;

ALTER TABLE `user_td_endless` 
ADD COLUMN `weekrank_reward` TINYINT NULL DEFAULT 0 AFTER `total_battle_time`;

CREATE TABLE `td_endless_week_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `week_start_time` int(11) DEFAULT '0',
  `rank_finish` tinyint(11) DEFAULT '0',
  `rank_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `week_start_time` (`week_start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_switch` 
ADD COLUMN  `fvc` int(10) DEFAULT '0' AFTER `hwt`,
ADD COLUMN  `bvc` int(10) DEFAULT '0' AFTER  `fvc`;



ALTER TABLE `mail_pvp`
ADD COLUMN `hero_wound_to_death` tinyint(1) DEFAULT '0' AFTER `massacre`,
ADD COLUMN `hero_dead_towound_users` varchar(2000) DEFAULT '' AFTER `slaughter_carnival_id`,
ADD COLUMN `hero_wound_tosurvived_users` varchar(2000) DEFAULT '' AFTER `hero_dead_towound_users`;


ALTER TABLE `user_world_boss_activity` 
ADD COLUMN `activity_type` INT NULL DEFAULT 0 AFTER `last_attack_time`;

update user_world_boss_activity set activity_type=3001 where activity_type=0;

ALTER TABLE `mail_world_boss_rank` 
ADD COLUMN `activity_type` INT NULL DEFAULT 0 AFTER `rank`;

CREATE TABLE `operation_worldbossnew_item_stat` (
  `id` bigint(20) NOT NULL,
  `lv1_count` int(11) DEFAULT '0',
  `lv2_count` int(11) DEFAULT '0',
  `lv3_count` int(11) DEFAULT '0',
  `lv4_count` int(11) DEFAULT '0',
  `lv5_count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `zombie_pet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `health_level` int(11) DEFAULT '0',
  `health_exp` int(11) DEFAULT '0',
  `intimacy_level` int(11) DEFAULT NULL,
  `intimacy_exp` int(11) DEFAULT NULL,
  `name` varchar(100) NOT NULL DEFAULT '',
  `free_heal_count` int(11) DEFAULT NULL,
  `last_free_heal_time` int(11) DEFAULT NULL,
  `gold_heal_count` int(11) DEFAULT NULL,
  `free_intimacy_count` int(11) DEFAULT NULL,
  `last_free_intimacy_time` int(11) DEFAULT NULL,
  `gift_intimacy_count` int(11) DEFAULT NULL,
  `explore_status` int(11) DEFAULT NULL,
  `explore_startTime` int(11) DEFAULT NULL,
  `explore_end_time` int(11) DEFAULT NULL,
  `explore_count` int(11) DEFAULT NULL,
  `explore_free_refresh_count` int(11) DEFAULT NULL,
  `explore_gold_refresh_count` int(11) DEFAULT NULL,
  `last_explore_reward_refresh_time` int(11) DEFAULT NULL,
  `explore_reward_quality` int(11) DEFAULT NULL,
  `explore_reward_gid` int(11) DEFAULT NULL,
  `explore_rewards` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_gid` (`user_id`,`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `zombie_pet` 
ADD COLUMN `last_operate_time` int(11) DEFAULT '0' AFTER `explore_rewards`;

ALTER TABLE `zombie_pet` 
ADD COLUMN `total_free_heal_count` int(11) DEFAULT '0' AFTER `last_operate_time`;



CREATE TABLE `zombie_pet_explore_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `pet_gid` int(11) DEFAULT '0',
  `quality` int(11) DEFAULT '0',
  `explore_time` int(11) DEFAULT NULL,
  `explore_rewards` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `zombie_pet_hospital` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `fluid` int(11) DEFAULT NULL,
  `fluid_max` int(11) DEFAULT '0',
  `last_update_fluid_time` int(11) DEFAULT '0',
  `wounded_map` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `zombie_tech` (
  `user_id` bigint(20) NOT NULL,
  `techs` varchar(1000) DEFAULT NULL,
  `use_in_city_defence` int(11) Not NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;




CREATE TABLE `operate_zombie_pet_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `operate_time` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `heal_type` int(11) DEFAULT '0',
  `intimacy_type` int(11) DEFAULT '0',
  `explore_type` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `operate_zombie_solider_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `operate_time` bigint(20) NOT NULL DEFAULT '0',
  `recrut_count` int(11) DEFAULT '0',
  `fight_count` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;


ALTER TABLE `user_hotsale` 
ADD COLUMN `special` int(11) DEFAULT '0' AFTER `item_id`;

ALTER TABLE `zombie_tech` 
ADD COLUMN `story_step` varchar(1000) DEFAULT NULL AFTER `use_in_city_defence`;

ALTER TABLE `mail_pvp` 
ADD COLUMN `zombie_hospital_users` varchar(2000) DEFAULT '' AFTER `hero_wound_tosurvived_users`;


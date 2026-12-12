ALTER TABLE `user_info` 
ADD COLUMN `endless_coin` INT NULL DEFAULT 0 AFTER `pcoin`;

ALTER TABLE `user_td_endless` 
ADD COLUMN `max_wave` INT NULL DEFAULT 0 AFTER `wave_entrance`,
ADD COLUMN `total_refresh_cost` INT NULL DEFAULT 0 AFTER `max_wave`,
ADD COLUMN `total_fight_count` INT NULL DEFAULT 0 AFTER `total_refresh_cost`,
ADD COLUMN `start_fight_time` INT NULL DEFAULT 0 AFTER `total_fight_count`,
ADD COLUMN `last_fight_time` INT NULL DEFAULT 0 AFTER `start_fight_time`,
ADD COLUMN `battle_time` INT NULL DEFAULT 0 AFTER `last_fight_time`,
ADD COLUMN `total_battle_time` INT NULL DEFAULT 0 AFTER `battle_time`;

ALTER TABLE `user_td_endless` 
CHANGE COLUMN `battle_time` `battle_time` FLOAT NULL DEFAULT '0' ,
CHANGE COLUMN `total_battle_time` `total_battle_time` FLOAT NULL DEFAULT '0' ;

CREATE TABLE `user_td_endless_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `level` int(11) DEFAULT '0',
  `win` tinyint(4) DEFAULT '0',
  `wave` int(11) DEFAULT '0',
  `max_wave` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `max_score` int(11) DEFAULT '0',
  `battle_time` int(11) DEFAULT '0',
  `total_battle_time` int(11) DEFAULT '0',
  `total_fight_count` int(11) DEFAULT '0',
  `refresh_cost` int(11) DEFAULT '0',
  `total_refresh_cost` int(11) DEFAULT '0',
  `start_fight_time` int(11) DEFAULT '0',
  `finish_fight_time` int(11) DEFAULT '0',
  `power` int(11) DEFAULT '0',
  `cheater` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`) USING BTREE,
  KEY `start_fight_time` (`start_fight_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `alliance_daily_boss_progress` 
CHANGE COLUMN `battle_users` `battle_users` VARCHAR(5000) NULL DEFAULT NULL ;

ALTER TABLE `mail_hospital_full`
ADD COLUMN `hero_wound_to_death` int(11) DEFAULT '0' AFTER `massacre_to_death`;

ALTER TABLE `mail_pvp`
ADD COLUMN `hero_wound_to_survived_count` int(11) DEFAULT '0' AFTER `massacre_count`,
ADD COLUMN `hero_dead_to_wound_count` int(11) DEFAULT '0' AFTER `hero_wound_to_survived_count`,
ADD COLUMN `hero_wound_to_death_count` int(11) DEFAULT '0' AFTER `hero_dead_to_wound_count`;


CREATE TABLE `user_endless_shop` (
  `user_id` bigint(20) NOT NULL,
  `shop_item_gids` varchar(255) NOT NULL DEFAULT '',
  `shop_item_buy_counts` varchar(255) NOT NULL DEFAULT '',
  `last_reset_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
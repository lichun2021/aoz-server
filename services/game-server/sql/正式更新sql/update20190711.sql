ALTER TABLE `space_war_user_flag` ADD COLUMN `node_id` BIGINT NULL AFTER `create_time`;

CREATE TABLE `space_war_battle_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `kill_count` bigint(20) NOT NULL DEFAULT '0',
  `dead_count` bigint(20) NOT NULL DEFAULT '0',
  `atk_win` bigint(20) NOT NULL DEFAULT '0',
  `def_win` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_war_kill_flag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `war_time` bigint(20) NOT NULL DEFAULT '0',
  `user_server_id` int(10) NOT NULL DEFAULT '0',
  `battle_server_id` int(10) NOT NULL DEFAULT '0',
  `kill_count` bigint(20) NOT NULL DEFAULT '0',
  `wound_count` bigint(20) NOT NULL DEFAULT '0',
  `dead_Count` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_server_id` (`user_server_id`) USING BTREE,
  KEY `battle_server_id` (`battle_server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `troop_info` 
ADD COLUMN `safe_remove_server_id` INT NULL AFTER `black_land`;

ALTER TABLE `user_slaughter_carnival_activity` 
ADD COLUMN `attack_score` BIGINT NULL AFTER `score`,
ADD COLUMN `defence_score` BIGINT NULL AFTER `attack_score`;




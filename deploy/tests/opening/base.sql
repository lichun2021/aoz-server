USE doomsday_activity;
CREATE TABLE `activity` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `type` int unsigned NOT NULL,
  `name` varchar(200) DEFAULT NULL,
  `description` varchar(4000) DEFAULT NULL,
  `begin_time` bigint unsigned NOT NULL,
  `end_time` bigint unsigned NOT NULL,
  `last_change_time` bigint DEFAULT '0',
  `visible` tinyint DEFAULT '1',
  `ind` int DEFAULT '0',
  `status` int NOT NULL,
  `file_name` varchar(100) DEFAULT NULL,
  `random_file_name` varchar(45) DEFAULT NULL,
  `preview_time` bigint DEFAULT '0',
  `endview_time` bigint DEFAULT '0',
  `is_notice` int DEFAULT '0',
  `scrap` tinyint DEFAULT '0',
  `recommend` tinyint DEFAULT '0',
  `recommend_begin_time` bigint DEFAULT '0',
  `recommend_end_time` bigint DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
USE doomsday_activity;
CREATE TABLE `activity_data` (
  `activity_id` int NOT NULL,
  `xml_data` mediumblob NOT NULL,
  `last_change_time` bigint NOT NULL,
  `enable` int DEFAULT '1',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
USE doomsday_activity;
CREATE TABLE `activity_server` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `activity_id` int NOT NULL,
  `server_id` int unsigned NOT NULL,
  `enable` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user1` (`activity_id`),
  KEY `user2` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
USE doomsday_activity;
CREATE TABLE `activity_type_weight` (
  `type_id` int NOT NULL,
  `name` varchar(500) DEFAULT NULL,
  `weight` int DEFAULT NULL,
  PRIMARY KEY (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
USE doomsday_game1;
CREATE TABLE `alliance_boss_global_state` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `start_time` bigint DEFAULT NULL,
  `end_time` bigint DEFAULT NULL,
  `reward_time` bigint DEFAULT NULL,
  `send_reward` tinyint DEFAULT NULL,
  `has_send_unopen_mail` tinyint unsigned DEFAULT '0',
  `final_wave_alliance` bigint DEFAULT '0',
  `final_wave_time` bigint DEFAULT '0',
  `final_wave_week_count` int DEFAULT '-1',
  `increase_rate` int DEFAULT '-1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
USE doomsday_cross_kingdom_war;
CREATE TABLE `super_cycle_time` (
  `server_id` int NOT NULL,
  `next_time` bigint NOT NULL DEFAULT '0',
  `adjust_reward_time` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
USE doomsday_cross_kingdom_war;
CREATE TABLE `super_cycle_war` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `week_start_time` bigint NOT NULL DEFAULT '0',
  `power_st` bigint NOT NULL DEFAULT '0',
  `power_et` bigint NOT NULL DEFAULT '0',
  `recruit_st` bigint NOT NULL DEFAULT '0',
  `recruit_et` bigint NOT NULL DEFAULT '0',
  `farm_st` bigint NOT NULL DEFAULT '0',
  `farm_et` bigint NOT NULL DEFAULT '0',
  `npc_st` bigint NOT NULL DEFAULT '0',
  `npc_et` bigint NOT NULL DEFAULT '0',
  `kill_st` bigint NOT NULL DEFAULT '0',
  `kill_et` bigint NOT NULL DEFAULT '0',
  `carnival1_st` bigint DEFAULT '0',
  `carnival1_et` bigint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `week_start_time` (`week_start_time`) USING BTREE,
  KEY `power_st` (`power_st`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
USE doomsday_cross_kingdom_war;
CREATE TABLE `super_cycle_war_realm` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `war_id` bigint NOT NULL DEFAULT '0',
  `server_id` int NOT NULL DEFAULT '0',
  `power_score` bigint NOT NULL DEFAULT '0',
  `power_reward` tinyint NOT NULL DEFAULT '0',
  `recruit_score` bigint NOT NULL DEFAULT '0',
  `recruit_reward` tinyint NOT NULL DEFAULT '0',
  `farm_score` bigint NOT NULL DEFAULT '0',
  `farm_reward` tinyint NOT NULL DEFAULT '0',
  `npc_score` bigint NOT NULL DEFAULT '0',
  `npc_reward` tinyint NOT NULL DEFAULT '0',
  `kill_score` bigint NOT NULL DEFAULT '0',
  `kill_reward` tinyint NOT NULL DEFAULT '0',
  `total_score` bigint NOT NULL DEFAULT '0',
  `total_reward` tinyint NOT NULL DEFAULT '0',
  `space_war_ticket` tinyint DEFAULT '0',
  `carnival1_score` bigint DEFAULT '0',
  `carnival1_reward` tinyint DEFAULT '0',
  `carnival_rob_score` bigint DEFAULT '0',
  `carnival_lost_score` bigint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
USE doomsday_activity;
CREATE TABLE `server_loop_open_time` (
  `server_id` int unsigned NOT NULL,
  `open_time` bigint unsigned NOT NULL,
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

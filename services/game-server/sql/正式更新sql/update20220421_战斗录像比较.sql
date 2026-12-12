CREATE TABLE `slow_battle` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `task_type` varchar(100) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `battle_id` bigint(20) DEFAULT NULL,
  `java_cost_time` int(11) DEFAULT NULL,
  `lua_cost_time` int(11) DEFAULT NULL,
  `battle_data` longtext,
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE `slow_battle` 
ADD COLUMN `replay_size` INT NULL DEFAULT 0 AFTER `create_time`,
ADD COLUMN `battle_duration` INT NULL DEFAULT 0 AFTER `replay_size`,
ADD COLUMN `attack_troop_count` INT NULL DEFAULT 0 AFTER `battle_duration`,
ADD COLUMN `defence_troop_count` INT NULL DEFAULT 0 AFTER `attack_user_count`;

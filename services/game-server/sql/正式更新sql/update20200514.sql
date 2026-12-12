CREATE TABLE `cross_mine_local_msg_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `msg_uuid` varchar(100) DEFAULT NULL,
  `msg_type` int(11) DEFAULT NULL,
  `response_time` bigint(20) DEFAULT NULL,
  `cost_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uuid` (`msg_uuid`),
  KEY `response time` (`response_time`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_local_user` (
  `user_id` bigint(20) NOT NULL,
  `attack_count` int(11) DEFAULT NULL,
  `refresh_time` bigint(20) DEFAULT NULL,
  `buy_count` int(11) DEFAULT NULL,
  `attack_time` bigint(20) DEFAULT NULL,
  `attack_uuid` varchar(100) DEFAULT NULL,
  `mine_node_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_mine_farm` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT '0',
  `node_level` int(11) DEFAULT '0',
  `farm` int(11) NOT NULL,
  `farm_time` int(11) NOT NULL,  
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_mine_occupy_empty` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT '0',
  `node_level` int(11) DEFAULT '0',
  `region_id` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_mine_battle` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `rob_resource` int(10) DEFAULT '0',
  `attacker_node_id` bigint(20) NOT NULL DEFAULT '0',
  `attacker` varchar(10000) DEFAULT NULL,
  `defender_node_id` bigint(20) NOT NULL DEFAULT '0',
  `defender` varchar(10000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `cross_mine_local_user` 
ADD COLUMN `create_time` BIGINT DEFAULT '0' AFTER `attack_count`;

ALTER TABLE `cross_mine_local_user` 
ADD COLUMN `error_recover_count` INT NULL DEFAULT 0 AFTER `mine_node_id`;

CREATE TABLE `user_new_battle_pass_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `buy_battle_pass` tinyint(4) DEFAULT '0',
  `buy_time` int(11) DEFAULT '0',
  `finish` tinyint(4) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_new_battle_pass_task` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `task_id` int(11) DEFAULT NULL,
  `cur_val` int(11) DEFAULT '0',
  `finish` tinyint(4) DEFAULT '0',
  `common_reward` tinyint(4) DEFAULT '0',
  `senior_reward` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`user_id`,`activity_id`,`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_new_battle_pass_task_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `task_index` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `task_normal` (`task_index`,`activity_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_new_battle_pass_activity` 
ADD COLUMN `notify_task_count` INT NULL DEFAULT -1 AFTER `finish_time`;

ALTER TABLE `user_new_battle_pass_task` 
ADD COLUMN `common_reward_time` BIGINT NULL DEFAULT 0 AFTER `senior_reward`,
ADD COLUMN `senior_reward_time` BIGINT NULL DEFAULT 0 AFTER `common_reward_time`;



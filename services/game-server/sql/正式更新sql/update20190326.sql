CREATE TABLE `user_lucky_draw_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `item_types` varchar(1000) DEFAULT '',
  `item_data` varchar(5000) DEFAULT '0',
  `taken_pos` varchar(1000) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_lucky_draw_activity` 
ADD COLUMN `total_multiple` INT NULL DEFAULT 0 AFTER `taken_pos`,
ADD COLUMN `total_round` INT NULL DEFAULT 0 AFTER `total_multiple`;

CREATE TABLE `activity_lucky_draw_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` int(11) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `send_mail_time` int(11) DEFAULT NULL,
  `send_mail` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_lucky_draw_select_stat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL,
  `select_pos` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `activity_pos` (`activity_id`,`select_pos`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `user_lucky_draw_activity` 
ADD COLUMN `total_item_count` INT(11) NULL DEFAULT 0 AFTER `total_round`,
ADD COLUMN `total_mojo_item_count` INT(11) NULL DEFAULT 0 AFTER `total_item_count`,
ADD COLUMN `total_take_count` INT(11) NULL DEFAULT 0 AFTER `total_mojo_item_count`,
ADD COLUMN `total_normal_count` INT(11) NULL DEFAULT 0 AFTER `total_take_count`;

ALTER TABLE `activity_lucky_draw_select_stat` 
ADD COLUMN `gid` INT(11) NULL AFTER `count`;

ALTER TABLE `user_info_ext` 
ADD COLUMN `last_package_pop_time` BIGINT(20) NULL DEFAULT 0 AFTER `ali_stage_task_finished`;

ALTER TABLE `operate_battle_log` 
ADD COLUMN `level_1_1` INT(11) NULL DEFAULT -1 AFTER `chapion_war_bet`,
ADD COLUMN `level_1_2` INT(11) NULL DEFAULT -1 AFTER `level_1_1`,
ADD COLUMN `level_2_1` INT(11) NULL DEFAULT -1 AFTER `level_1_2`,
ADD COLUMN `level_2_2` INT(11) NULL DEFAULT -1 AFTER `level_2_1`,
ADD COLUMN `level_3_1` INT(11) NULL DEFAULT -1 AFTER `level_2_2`,
ADD COLUMN `level_3_2` INT(11) NULL DEFAULT -1 AFTER `level_3_1`;


CREATE TABLE `operate_farm_high_energe_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `level_1` int(11) DEFAULT '0',
  `level_2` int(11) DEFAULT '0',
  `level_3` int(11) DEFAULT '0',
  `level_4` int(11) DEFAULT '0',
  `level_5` int(11) DEFAULT '0',
  `level_6` int(11) DEFAULT '0',  
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_lucky_draw_special_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `create_time` bigint(20) unsigned NOT NULL,
  `step` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `multiple` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


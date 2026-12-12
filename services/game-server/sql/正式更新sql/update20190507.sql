CREATE TABLE `user_follow_camel_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `follow_time` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;


ALTER TABLE `user_shopin`
ADD COLUMN `high_energe_ore` int(11) NOT NULL  DEFAULT '0' AFTER `iron_num`,
ADD COLUMN `high_energe_ore_num` int(11) NOT NULL  DEFAULT '0' AFTER `high_energe_ore`;


CREATE TABLE `activity_slaughter_carnival_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` int(11) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `send_rank_time` int(11) DEFAULT NULL,
  `send_rank_mail` tinyint(4) DEFAULT NULL,
  `return_wound_time` int(11) DEFAULT NULL,
  `return_wound_soldier` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_slaughter_carnival_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `score` bigint(20) DEFAULT '0',
  `wound_soldier` varchar(5000) DEFAULT NULL,
  `return_wound_soldier` tinyint(4) DEFAULT '0',
  `cure_soldier` varchar(5000) DEFAULT NULL,
  `cure_finish_time` bigint(20) DEFAULT NULL,
  `attack_record` varchar(5000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_slaughter_carnival_activity` 
ADD COLUMN `user_city_level` INT(11) NULL AFTER `attack_record`,
ADD COLUMN `task_level` INT(11) NULL AFTER `user_city_level`,
ADD COLUMN `finish_targets` VARCHAR(100) NULL AFTER `task_level`;

ALTER TABLE `user_slaughter_carnival_activity` 
ADD COLUMN `return_wound_time` BIGINT(20) NULL AFTER `return_wound_soldier`;

ALTER TABLE `mail_pvp` 
ADD COLUMN `slaughter_carnival_id` BIGINT(20) NULL DEFAULT 0 AFTER `massacre_count`;


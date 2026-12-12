CREATE TABLE `user_diligence` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `gid` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `current_value` bigint(20) DEFAULT NULL,
  `refresh_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

ALTER TABLE `user_info`
ADD COLUMN `zcoin` int(11) NOT NULL DEFAULT '0' AFTER `world_stage_reward`;

CREATE TABLE `user_sea_shop2` (
  `user_id` bigint(20) NOT NULL,
  `shop_buy` varchar(255) NOT NULL DEFAULT '',
  `user_buy` varchar(255) NOT NULL DEFAULT '',
  `refresh_time` bigint(20) NOT NULL DEFAULT '0',
  `reset_times` bigint(20) NOT NULL DEFAULT '0',
  `last_reset_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_diligence_total` (
  `user_id` bigint(20) NOT NULL,
  `value` int(11) NOT NULL DEFAULT 0,
  `step_status` varchar(255) NOT NULL DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_package_gift` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `send_userid` bigint(20) NOT NULL DEFAULT '0',
  `send_action` int(11) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `reward_time` bigint(20) DEFAULT NULL,
  `rewards` varchar(1000) DEFAULT NULL,
  `anonymous` int(11) NOT NULL DEFAULT '0',
  `rewarded` int(11) NOT NULL DEFAULT '0',
  `package_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `troop_info` 
ADD COLUMN `count` INT(11) NULL DEFAULT 1 AFTER `node_size`;

CREATE TABLE `operate_device_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `device_id` varchar(1000) DEFAULT NULL,
  `device_model` varchar(1000) DEFAULT NULL,
  `login_count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `device_id` (`device_id`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `artifact_boss_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `boss_week` bigint(20) DEFAULT '0',
  `fight_count` int(10) DEFAULT '0',
  `fight_count_list` varchar(1000) DEFAULT '',
  `common` int(11) DEFAULT '0',
  `senior` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `artifact_boss_node` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `gid` int(10) unsigned NOT NULL DEFAULT '0',
  `level` int(10) unsigned NOT NULL DEFAULT '0',
  `node_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `node_id` (`node_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `artifact_boss_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `boss_week` bigint(20) unsigned NOT NULL DEFAULT '0',
  `diff` int(11) DEFAULT '0',
  `gids` varchar(1000) DEFAULT '',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `artifact_boss_alliance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `boss_week` bigint(20) DEFAULT '0',
  `fight_count` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `alliance` (`alliance_id`,`activity_id`,`boss_week`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_artifact_boss_alliance_stage` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `boss_week` bigint(20) NOT NULL DEFAULT '0',
  `fight_count` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `artifact_boss_alliance` 
ADD COLUMN `fight_count_list` VARCHAR(1000) NULL AFTER `fight_count`;

CREATE TABLE `mail_rally_failed` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `gid` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `troop_info` 
ADD COLUMN `temp_used_stamina` int(11) DEFAULT  '0' AFTER `used_stamina`;

ALTER TABLE `user_switch` 
ADD COLUMN `hwt` varchar(255) DEFAULT '' AFTER `aht`;


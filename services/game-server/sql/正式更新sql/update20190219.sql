CREATE TABLE `user_castle_upgrade_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `level` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_daily_boss_progress` (
  `alliance_id` bigint(20) unsigned NOT NULL,
  `current_index` int(10) unsigned NOT NULL,
  `hp_percent` double unsigned NOT NULL,
  `current_kill_count` int(10) unsigned NOT NULL,
  `battle_users` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_alliance_daily_boss` (
  `user_id` bigint(20) NOT NULL,
  `fight_count` int(11) DEFAULT '0',
  `refresh_time` bigint(20) DEFAULT '0',
  `damage_percent` double DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_daily_boss_user_rank` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `rank` int(11) NOT NULL DEFAULT '0',
  `damage` int(11) NOT NULL DEFAULT '0',  
  `win` tinyint(1) NOT NULL DEFAULT '0',    
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operation_worldboss_item_stat` (
  `id` bigint(20) NOT NULL,
  `lv1_count` int(11) DEFAULT '0',
  `lv2_count` int(11) DEFAULT '0',
  `lv3_count` int(11) DEFAULT '0',
  `lv4_count` int(11) DEFAULT '0',
  `lv5_count` int(11) DEFAULT '0',  
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operation_cheater_monitor` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `chat_num` int(11) DEFAULT '0',
  `active_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `operate_recruit_soldier_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `lvl` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',  
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `mail_alliance_daily_boss_user_rank` 
ADD COLUMN `gid` INT(11) NULL DEFAULT 0 AFTER `win`;

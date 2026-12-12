CREATE TABLE `alliance_stage_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL,
  `task_id` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `cur_val` bigint(20) DEFAULT NULL,
  `tar_val` bigint(20) DEFAULT NULL,
  `guide` tinyint(1) DEFAULT NULL,
  `task_r` tinyint(1) DEFAULT NULL,
  `group_r` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`alliance_id`) USING BTREE,
  KEY `task_id` (`task_id`) USING BTREE,
  KEY `group_id` (`group_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;


ALTER TABLE `alliance` 
ADD COLUMN `init_stage_task` INT(11) NOT NULL DEFAULT 0 AFTER `guarantee_time`;

CREATE TABLE `user_realm_excite_act` (
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `start_tip` tinyint(1) DEFAULT '0',
  `reward_tip` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_realm_excite_alli` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_realm_excite_contribute` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  `min_contribute` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_realm_excite_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `city_lvl` int(11) DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  `stage_ids` varchar(1000) DEFAULT '',
  `min_tech_power` int(11) DEFAULT '0',
  `min_build_power` int(11) DEFAULT '0',
  `buy_free_num` int(11) DEFAULT '0',
  `buy_free_nime` bigint(20) DEFAULT '0',
  `buy_reset_num` int(11) DEFAULT '0',
  `buy_reset_time` bigint(20) DEFAULT '0',
  `sell_free_num` int(11) DEFAULT '0',
  `sell_free_time` bigint(20) DEFAULT '0',
  `sell_reset_num` int(11) DEFAULT '0',
  `sell_reset_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_realm_excite` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `cate` int(10) DEFAULT '0',
  `v1` varchar(1000) DEFAULT NULL,
  `v2` varchar(1000) DEFAULT NULL,
  `v3` varchar(1000) DEFAULT NULL,
  `v4` varchar(1000) DEFAULT NULL,
  `v5` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_alliance_stage_task_finish` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `task_index` int(11) DEFAULT '0',
  `target_num` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `alliance_daily_boss_progress` 
ADD COLUMN `final_kill_time` INT(10) NULL DEFAULT 0 AFTER `battle_users`;

DROP TABLE IF EXISTS user_castle_upgrade_activity;
CREATE TABLE `user_castle_upgrade_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `cur_lvl` int(11) DEFAULT '0',
  `tar_lvl` int(11) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext`
ADD COLUMN  `ali_stage_task_finished` varchar(2000) DEFAULT '' AFTER `licu1`;




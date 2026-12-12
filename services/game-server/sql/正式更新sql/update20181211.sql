CREATE TABLE `high_energe_ore_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `nodeid` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info` 
ADD COLUMN `high_energe_ore` INT(10) NULL DEFAULT 0 AFTER `icon`;

CREATE TABLE `user_high_energe_ore` (
  `user_id` bigint(20) unsigned NOT NULL,
  `open_level` int(11) DEFAULT NULL,
  `refresh_time` bigint(20) DEFAULT NULL,
  `farm_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_battle_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `pvp` int(11) DEFAULT '0',
  `fastpvp` int(11) DEFAULT '0',
  `pve` int(11) DEFAULT '0',
  `gather_f` int(11) DEFAULT '0',
  `gather_o` int(11) DEFAULT '0',
  `gather_r` int(11) DEFAULT '0',
  `gather_i` int(11) DEFAULT '0',
  `gather_g` int(11) DEFAULT '0',
  `gather_h` int(11) DEFAULT '0',  
  `ruins` int(11) DEFAULT '0',
  `challenge` int(11) DEFAULT '0',
  `rebel` int(11) DEFAULT '0',
  `terri_def` int(11) DEFAULT '0',
  `elite_war` tinyint(1) DEFAULT '0',
  `elite_advt` tinyint(1) DEFAULT '0',
  `realm_war` tinyint(1) DEFAULT '0',
  `cross_rw` tinyint(1) DEFAULT '0',
  `void_war` tinyint(1) DEFAULT '0',
  `legend_war` tinyint(1) DEFAULT '0',
  `chapion_war` tinyint(1) DEFAULT '0',
  `chapion_war_bet` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_build_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `lv1` bigint(20) DEFAULT '0',
  `lv1_add` bigint(20) DEFAULT '0',
  `lv1_use` bigint(20) DEFAULT '0',
  `lv2` bigint(20) DEFAULT '0',
  `lv2_add` bigint(20) DEFAULT '0',
  `lv2_use` bigint(20) DEFAULT '0',
  `lv3` bigint(20) DEFAULT '0',
  `lv3_add` bigint(20) DEFAULT '0',
  `lv3_use` bigint(20) DEFAULT '0',
  `lv4` bigint(20) DEFAULT '0',
  `lv4_add` bigint(20) DEFAULT '0',
  `lv4_use` bigint(20) DEFAULT '0',
  `lv5` bigint(20) DEFAULT '0',
  `lv5_add` bigint(20) DEFAULT '0',
  `lv5_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_cure_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `lv1` bigint(20) DEFAULT '0',
  `lv1_add` bigint(20) DEFAULT '0',
  `lv1_use` bigint(20) DEFAULT '0',
  `lv2` bigint(20) DEFAULT '0',
  `lv2_add` bigint(20) DEFAULT '0',
  `lv2_use` bigint(20) DEFAULT '0',
  `lv3` bigint(20) DEFAULT '0',
  `lv3_add` bigint(20) DEFAULT '0',
  `lv3_use` bigint(20) DEFAULT '0',
  `lv4` bigint(20) DEFAULT '0',
  `lv4_add` bigint(20) DEFAULT '0',
  `lv4_use` bigint(20) DEFAULT '0',
  `lv5` bigint(20) DEFAULT '0',
  `lv5_add` bigint(20) DEFAULT '0',
  `lv5_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_general_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `lv1` bigint(20) DEFAULT '0',
  `lv1_add` bigint(20) DEFAULT '0',
  `lv1_use` bigint(20) DEFAULT '0',
  `lv2` bigint(20) DEFAULT '0',
  `lv2_add` bigint(20) DEFAULT '0',
  `lv2_use` bigint(20) DEFAULT '0',
  `lv3` bigint(20) DEFAULT '0',
  `lv3_add` bigint(20) DEFAULT '0',
  `lv3_use` bigint(20) DEFAULT '0',
  `lv4` bigint(20) DEFAULT '0',
  `lv4_add` bigint(20) DEFAULT '0',
  `lv4_use` bigint(20) DEFAULT '0',
  `lv5` bigint(20) DEFAULT '0',
  `lv5_add` bigint(20) DEFAULT '0',
  `lv5_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_march_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `lv1` bigint(20) DEFAULT '0',
  `lv1_add` bigint(20) DEFAULT '0',
  `lv1_use` bigint(20) DEFAULT '0',
  `lv2` bigint(20) DEFAULT '0',
  `lv2_add` bigint(20) DEFAULT '0',
  `lv2_use` bigint(20) DEFAULT '0',
  `lv3` bigint(20) DEFAULT '0',
  `lv3_add` bigint(20) DEFAULT '0',
  `lv3_use` bigint(20) DEFAULT '0',
  `lv4` bigint(20) DEFAULT '0',
  `lv4_add` bigint(20) DEFAULT '0',
  `lv4_use` bigint(20) DEFAULT '0',
  `lv5` bigint(20) DEFAULT '0',
  `lv5_add` bigint(20) DEFAULT '0',
  `lv5_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_recruit_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `lv1` bigint(20) DEFAULT '0',
  `lv1_add` bigint(20) DEFAULT '0',
  `lv1_use` bigint(20) DEFAULT '0',
  `lv2` bigint(20) DEFAULT '0',
  `lv2_add` bigint(20) DEFAULT '0',
  `lv2_use` bigint(20) DEFAULT '0',
  `lv3` bigint(20) DEFAULT '0',
  `lv3_add` bigint(20) DEFAULT '0',
  `lv3_use` bigint(20) DEFAULT '0',
  `lv4` bigint(20) DEFAULT '0',
  `lv4_add` bigint(20) DEFAULT '0',
  `lv4_use` bigint(20) DEFAULT '0',
  `lv5` bigint(20) DEFAULT '0',
  `lv5_add` bigint(20) DEFAULT '0',
  `lv5_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_res_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `mojo` bigint(20) DEFAULT '0',
  `mojo_add` bigint(20) DEFAULT '0',
  `mojo_use` bigint(20) DEFAULT '0',
  `food` bigint(20) DEFAULT '0',
  `food_add` bigint(20) DEFAULT '0',
  `food_use` bigint(20) DEFAULT '0',
  `oil` bigint(20) DEFAULT '0',
  `oil_add` bigint(20) DEFAULT '0',
  `oil_use` bigint(20) DEFAULT '0',
  `rare_earth` bigint(20) DEFAULT '0',
  `rare_earth_add` bigint(20) DEFAULT '0',
  `rare_earth_use` bigint(20) DEFAULT '0',
  `iron` bigint(20) DEFAULT '0',
  `iron_add` bigint(20) DEFAULT '0',
  `iron_use` bigint(20) DEFAULT '0',
  `high_energe_ore` bigint(20) DEFAULT '0',
  `high_energe_ore_add` bigint(20) DEFAULT '0',
  `high_energe_ore_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_research_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `lv1` bigint(20) DEFAULT '0',
  `lv1_add` bigint(20) DEFAULT '0',
  `lv1_use` bigint(20) DEFAULT '0',
  `lv2` bigint(20) DEFAULT '0',
  `lv2_add` bigint(20) DEFAULT '0',
  `lv2_use` bigint(20) DEFAULT '0',
  `lv3` bigint(20) DEFAULT '0',
  `lv3_add` bigint(20) DEFAULT '0',
  `lv3_use` bigint(20) DEFAULT '0',
  `lv4` bigint(20) DEFAULT '0',
  `lv4_add` bigint(20) DEFAULT '0',
  `lv4_use` bigint(20) DEFAULT '0',
  `lv5` bigint(20) DEFAULT '0',
  `lv5_add` bigint(20) DEFAULT '0',
  `lv5_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_chat_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `alli_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `topic_id` bigint(20) NOT NULL DEFAULT '0',
  `at_user_id` bigint(20) NOT NULL DEFAULT '0',
  `at_alli_id` bigint(20) NOT NULL DEFAULT '0',
  `at_server_id` int(10) DEFAULT '0',
  `def_type` int(10) DEFAULT '0',
  `def_lan` int(10) DEFAULT '0',
  `def_text` longtext,
  `date_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `alli_id` (`alli_id`) USING BTREE,
  KEY `topic_id` (`topic_id`) USING BTREE,
  KEY `at_user_id` (`at_user_id`) USING BTREE,
  KEY `at_alli_id` (`at_alli_id`) USING BTREE,
  KEY `def_type` (`def_type`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=976 DEFAULT CHARSET=utf8;

CREATE TABLE `operate_icon_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `log_type` bigint(20) DEFAULT '0',
  `v1` bigint(20) DEFAULT '0',
  `v2` bigint(20) DEFAULT '0',
  `v3` bigint(20) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_high_energe_ore_mine_open` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `game_error_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NULL,
  `data` LONGTEXT NULL,
  `msg` LONGTEXT NULL,
  `name` VARCHAR(100) NULL,
  `create_time` BIGINT NULL,
  PRIMARY KEY (`id`));

CREATE TABLE `batch_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `target_id` bigint(20) DEFAULT NULL,
  `operation_type` int(11) DEFAULT '0',
  `value` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

  
  
  
ALTER TABLE `topic_info` 
ADD COLUMN `equip_excellent_gid` int(11) DEFAULT '0',
ADD COLUMN  `equip_excellent_value` int(11) DEFAULT '0',
ADD COLUMN  `equip_strength_lvl` int(11) DEFAULT '0';

ALTER TABLE `alliance_chat` 
ADD COLUMN `equip_excellent_gid` int(11) DEFAULT '0',
ADD COLUMN  `equip_excellent_value` int(11) DEFAULT '0',
ADD COLUMN  `equip_strength_lvl` int(11) DEFAULT '0';

CREATE TABLE `server_shield_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `shield_version` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `shielded` tinyint(4) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `shield_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `shield_version` (`shield_version`),
  KEY `shielded` (`shielded`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `royal_server_config` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `extranet_ip` varchar(1000) DEFAULT NULL,
   `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
   `extranet_http_port` int(11) NOT NULL DEFAULT '0',
   `intranet_ip` varchar(1000) DEFAULT NULL,
   `intranet_port` int(11) NOT NULL DEFAULT '0',
   `status` int(11) NOT NULL DEFAULT '0',
   PRIMARY KEY (`id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `royal_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `preview_time` int(10) DEFAULT '0',
  `start_time` int(10) DEFAULT '0',
  `end_time` int(10) DEFAULT '0',
  `endview_time` int(10) DEFAULT '0',
  `status` int(10) DEFAULT '0',
  `fight1_s1` int(10) DEFAULT '0',
  `fight1_s2` int(10) DEFAULT '0',
  `fight1_s3` int(10) DEFAULT '0',
  `fight1_end` int(10) DEFAULT '0',
  `fight2_s1` int(10) DEFAULT '0',
  `fight2_s2` int(10) DEFAULT '0',
  `fight2_s3` int(10) DEFAULT '0',
  `fight2_end` int(10) DEFAULT '0',
  `fight3_s1` int(10) DEFAULT '0',
  `fight3_s2` int(10) DEFAULT '0',
  `fight3_s3` int(10) DEFAULT '0',
  `fight3_end` int(10) DEFAULT '0',
  `servers` varchar(2000) DEFAULT '',
  `battle_server_id` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_flag_server` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(10) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `fight1_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight1_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight1_score3` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score3` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score3` bigint(20) NOT NULL DEFAULT '0',
  `prepare_mail` int(10) DEFAULT '0',
  `start_mail1` int(10) DEFAULT '0',
  `start_mail2` int(10) DEFAULT '0',
  `start_mail3` int(10) DEFAULT '0',
  `finish_mail` int(10) DEFAULT '0',
  `settle` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_flag_alliance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `fight1_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight1_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight1_score3` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score3` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score3` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `royal_war_flag_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `battle_field` int(11) NOT NULL DEFAULT '0',
  `fight1_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight1_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight1_score3` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight2_score3` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score1` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score2` bigint(20) NOT NULL DEFAULT '0',
  `fight3_score3` bigint(20) NOT NULL DEFAULT '0',
  `coupons1` bigint(20) DEFAULT '0',
  `coupons2` bigint(20) DEFAULT '0',
  `coupons3` bigint(20) DEFAULT '0',
  `fight1_pass` tinyint(1) DEFAULT '0',
  `fight2_pass` tinyint(1) DEFAULT '0',
  `fight3_pass` tinyint(1) DEFAULT '0',
  `occupy_score` bigint(20) DEFAULT '0',
  `occupy_score2` bigint(20) DEFAULT '0',
  `occupy_score3` bigint(20) DEFAULT '0',
  `join_reward` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `battle_field` (`battle_field`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_troop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `from_node` bigint(20) DEFAULT '0',
  `to_node` bigint(20) DEFAULT '0',
  `rally_node` bigint(20) DEFAULT '0',
  `march_type` int(10) DEFAULT '0',
  `march_status` int(10) DEFAULT '0',
  `resource` varchar(2000) DEFAULT '',
  `start_march_time` bigint(20) DEFAULT '0',
  `march_time` int(11) DEFAULT '0',
  `end_march_time` bigint(20) DEFAULT '0',
  `refresh_farm_time` bigint(20) DEFAULT '0',
  `end_farm_time` bigint(20) DEFAULT '0',
  `end_battle_time` bigint(20) DEFAULT '0',
  `start_rally_time` bigint(20) DEFAULT '0',
  `farm_speed` float DEFAULT '0',
  `res_load` int(11) DEFAULT '0',
  `soldiers` varchar(2000) DEFAULT NULL,
  `position` float DEFAULT '0',
  `rally_leader` bigint(20) DEFAULT NULL,
  `rally_leader_user` bigint(20) DEFAULT NULL,
  `rally_partners` varchar(2000) DEFAULT NULL,
  `used_stamina` int(11) DEFAULT '0',
  `pet_stamina` int(11) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `battle_field` int(11) DEFAULT  '0',
  `march_speed` float DEFAULT '0',
  `march_pve_rate` float DEFAULT '0',
  `pet_battle1` tinyint(4) DEFAULT '0',
  `pet_battle2` tinyint(4) DEFAULT '0',
  `expire_time` int(11) DEFAULT  '0',
  `status` int(11) DEFAULT '0',
  `path_nodes` varchar(5000) DEFAULT NULL,
  `item_gids` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`),
  KEY `battle_field` (`battle_field`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_node_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) unsigned NOT NULL,
  `gid` int(10) unsigned NOT NULL DEFAULT '0',
  `level` int(10) unsigned NOT NULL DEFAULT '0',
  `hp` double NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `battle_field` int(11) NOT NULL DEFAULT '0',
  `create_time` int(20) NOT NULL DEFAULT '0',
  `expire_time` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `node_id` (`node_id`) USING BTREE,
  KEY `battle_field` (`battle_field`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_node_city` (
  `user_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `battle_field` int(11) NOT NULL DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `max_hp` int(10) DEFAULT '0',
  `cur_hp` int(10) DEFAULT '0',
  `shield` bigint(20) DEFAULT '0',
  `fog` bigint(20) DEFAULT '0',
  `city_level` int(10) DEFAULT '0',
  `tower_level` int(10) DEFAULT '0',
  `max_reforcement` int(10) DEFAULT '0',
  `buffs` varchar(2000) DEFAULT '',
  `max_rally_solider` int(10) DEFAULT '0',
  `max_rally_troop` int(10) DEFAULT '0',
  `max_reinforce` int(10) DEFAULT '0',
  `academy_techs` varchar(4000) DEFAULT '',
  `user_techs` varchar(4000) DEFAULT '',
  `equip_techs` varchar(4000) DEFAULT '',
  `badge_techs` varchar(4000) DEFAULT '',
  `magics` varchar(200) DEFAULT '',
  `city_effect` int(10) DEFAULT '0',
  `march_effect` int(10) DEFAULT '0',
  `pet_name` varchar(100) DEFAULT '',
  `pet_gid` int(10) DEFAULT '0',
  `pet_advance_level` int(10) DEFAULT '0',
  `pet_skill` varchar(1000) DEFAULT '',
  `pet_troop_id` bigint(20) DEFAULT '0',
  `artifacts` varchar(250) DEFAULT '',
  `excellent_equips` varchar(250) DEFAULT '',
  `statues` varchar(1000) DEFAULT '',
  `pet_name2` varchar(100) DEFAULT '',
  `pet_gid2` int(10) DEFAULT '0',
  `pet_advance_level2` int(10) DEFAULT '0',
  `pet_skill2` varchar(200) DEFAULT '',
  `pet_troop_id2` bigint(20) DEFAULT '0',
  `city_title` int(11) DEFAULT '0',
  `chat_box` int(11) DEFAULT '0',
  `heros` text,
  `equips` text,
  `titans` text,
  `title_effect` int(11) DEFAULT '0',
  `nuclear_count` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `battle_field` (`battle_field`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_army` (
  `user_id` bigint(20) NOT NULL,
  `all_soldier_map` varchar(2000) DEFAULT '',
  `soldier_map` varchar(2000) DEFAULT '',
  `wounded_map` varchar(2000) DEFAULT '',
  `puppet_map` varchar(2000) DEFAULT '',
  `war_id` bigint(20) DEFAULT '0',
  `pet_name` varchar(2000) DEFAULT '',
  `pet_gid` int(10) DEFAULT '0',
  `pet_advance_level` int(10) DEFAULT '0',
  `pet_skill` varchar(2000) DEFAULT '',
  `pet_troop_id` bigint(20) DEFAULT '0',
  `city_node_id` bigint(20) DEFAULT '0',
  `shield` tinyint(1) DEFAULT '0',
  `fog` tinyint(1) DEFAULT '0',
  `max_hp` int(10) DEFAULT '0',
  `cur_hp` int(10) DEFAULT '0',
  `buff_map` varchar(5000) DEFAULT '',
  `treatment_map` varchar(2000) DEFAULT '',
  `finish_time` bigint(20) DEFAULT '0',
  `tower_level` int(10) DEFAULT '0',
  `treat_cur` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_buff` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `status` int(10) NOT NULL DEFAULT '0',
  `gid` int(10) NOT NULL DEFAULT '0',
  `level` int(10) NOT NULL DEFAULT '0',
  `count` int(10) NOT NULL DEFAULT '0',
  `expire_time` bigint(20) DEFAULT '0',
  `from_user_name` varchar(100) DEFAULT NULL,
  `from_alliance_name` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `royal_alli_info` (
   `id` bigint(20) NOT NULL,
   `name` varchar(1000) DEFAULT NULL,
   `short_name` varchar(1000) DEFAULT NULL,
   `language` int(10) DEFAULT NULL,
   `flag` varchar(45) NOT NULL,
   `custom_flag` bigint(20) NOT NULL DEFAULT '0',
   `custom_flag_effect` int(10) NOT NULL DEFAULT '0',
   `power` bigint(20) NOT NULL DEFAULT '0',
   `server_id` int(10) NOT NULL,
   `demolish` tinyint(4) DEFAULT '0',
   `member_count` int(10) DEFAULT '0',
   `dismiss` tinyint(4) DEFAULT '0',
   `familys` varchar(1000) DEFAULT '',
   PRIMARY KEY (`id`),
   KEY `server_id` (`server_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_titan` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `name` varchar(200) DEFAULT NULL COMMENT '泰坦名字',
  `gid` int(11) DEFAULT '0',
  `advance_level` int(11) DEFAULT '0' COMMENT '泰坦阶数',
  `troop_id` bigint(20) DEFAULT '0' COMMENT '泰坦是否出征 出征的时候值是部队id',
  `skills` varchar(200) DEFAULT NULL COMMENT '泰坦技能',
  `wear_skin` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_user_info` (
  `id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `language` int(10) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `sys_icon` bigint(20) NOT NULL DEFAULT '0',
  `cus_icon` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `kingdom_member_gid` int(10) NOT NULL DEFAULT '0',
  `power` bigint(20) NOT NULL DEFAULT '0',
  `city_level` int(10) NOT NULL DEFAULT '0',
  `user_level` int(10) NOT NULL DEFAULT '0',
  `alliance_rank` int(10) NOT NULL DEFAULT '0',
  `tower_level` int(10) NOT NULL DEFAULT '0',
  `city_node_id` bigint(20) DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `kingdom_helper_gid` int(10) DEFAULT '0',
  `queen` int(11) NOT NULL DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_user_watch` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `battle_field` int(11) DEFAULT NULL,
  `b_quit` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_war` (`user_id`,`war_id`),
  KEY `war_field` (`war_id`,`battle_field`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `royal_war_pass_out` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `user_score` bigint(20) DEFAULT '0',
  `user_rank` int(11) DEFAULT '0',
  `up_limit` int(11) DEFAULT '0',
  `up_state` int(11) DEFAULT '0',
  `reward_state` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_inspire` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `effects` varchar(45) DEFAULT NULL,
  `last_inspire_time` int(11) DEFAULT NULL,
  `inspire_count` int(11) DEFAULT NULL,
  `inspire_total_count` int(11) DEFAULT NULL,
  `status` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_war` (`user_id`,`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `royal_war_airdrop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `battle_status` int(11) DEFAULT '0',
  `stage` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `origin_price` int(11) DEFAULT '0',
  `discount` int(11) DEFAULT '0',
  `price` int(11) DEFAULT '0',
  `idx` int(11) DEFAULT '0',
  `status` int(11) DEFAULT '0',
  `effect` varchar(2000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_fighter` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `game_fighter_id` bigint(20) NOT NULL,
  `number` int(11) NOT NULL,
  `name` varchar(100) DEFAULT '',
  `gid` int(11) NOT NULL,
  `level` int(11) NOT NULL,
  `advance` int(11) DEFAULT '0',
  `advance_num` int(11) DEFAULT '0',
  `troop_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_fighter_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) NOT NULL,
  `level` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE royal_war_node_city ADD fighters text NULL AFTER title_effect;

ALTER TABLE royal_war_troop ADD fighter_id bigint(20) DEFAULT 0 NULL AFTER soldiers;
ALTER TABLE royal_war_troop ADD power int(11) DEFAULT 0 NULL;

ALTER TABLE `mail_pvp` 
ADD COLUMN `royal_war_id` BIGINT(20) NULL ,
ADD COLUMN `item_gid` INT(11) NULL ;
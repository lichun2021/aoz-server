CREATE TABLE `activity_monster_state` (
  `id` bigint(20) unsigned NOT NULL,
  `start_time` bigint(20) unsigned NOT NULL,
  `end_time` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `state` tinyint(3) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_notic_state` (
  `user_id` bigint(20) NOT NULL,
  `activity_ids` varchar(8000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_npc_node` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) unsigned NOT NULL,
  `gid` int(10) unsigned NOT NULL DEFAULT '0',
  `level` int(10) unsigned NOT NULL DEFAULT '0',
  `fight_count` int(10) unsigned NOT NULL DEFAULT '0',
  `hp` double NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `finished` int(11) NOT NULL DEFAULT '0',
  `count` int(11) DEFAULT '0',
  `data` varchar(500) DEFAULT NULL,
  `value1` int(11) DEFAULT '0',
  `value2` int(11) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_battle_cost_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `cost` varchar(5000) DEFAULT NULL,
  `cost_time` bigint(20) DEFAULT NULL,
  `status` int(10) DEFAULT '0',
  `request_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_battle_flag_alliance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `declare_time` bigint(20) DEFAULT '0',
  `declare_mail` tinyint(4) DEFAULT '0',
  `reminder_mail` tinyint(4) DEFAULT '0',
  `reminder20` tinyint(4) DEFAULT '0',
  `settle` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_battle_flag_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `user_id` bigint(20) DEFAULT '0',
  `protect` tinyint(4) DEFAULT '0',
  `settle` tinyint(4) DEFAULT '0',
  `winer_rewards` varchar(1000) DEFAULT '',
  `loser_rewards` varchar(1000) DEFAULT '',
  `diff_rewards` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_battle_share_report` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(11) DEFAULT '0',
  `battle_data` longtext,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_battle_spy` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `node_id` int(11) DEFAULT '0',
  `enemy` longtext,
  `spy_time` int(11) DEFAULT '0',
  `enemy_alliance` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_pve_battle_report_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` bigint(20) DEFAULT '0',
  `user_id` bigint(20) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `attack` tinyint(4) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `win` tinyint(4) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `quick_fight` tinyint(4) DEFAULT '0',
  `attackers` MEDIUMTEXT,
  `defenders` MEDIUMTEXT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_pve_battle_reprot` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `data` longtext,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_pve_troop_basic` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `soldier` varchar(1200) NOT NULL,
  `fighter_id` BIGINT(20) DEFAULT 0 NULL,
  `from_node_id` bigint(20) unsigned NOT NULL,
  `to_node_id` bigint(20) unsigned NOT NULL,
  `troop_status` tinyint(3) unsigned NOT NULL,
  `start_march_time` bigint(20) unsigned NOT NULL,
  `march_time` bigint(20) unsigned NOT NULL,
  `end_march_time` bigint(20) unsigned NOT NULL,
  `war_id` bigint(20) unsigned NOT NULL,
  `march_type` int(10) unsigned NOT NULL,
  `start_position` double NOT NULL,
  `is_valid` tinyint(3) unsigned DEFAULT '0',
  `is_withdraw` tinyint(3) unsigned DEFAULT '0',
  `is_retreat` tinyint(3) unsigned DEFAULT '0',
  `buffs` varchar(100) DEFAULT NULL,
  `troop_type` int(10) unsigned DEFAULT NULL,
  `transfer_node_id` bigint(20) unsigned DEFAULT '0',
  `fighter_advance_level` int(11) DEFAULT 0 NULL,
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id` (`user_id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_pve_troop_extra` (
  `id` bigint(20) unsigned NOT NULL,
  `conf_id` int(10) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `next_move_time` bigint(20) DEFAULT '0',
  `last_move_time` bigint(20) DEFAULT '0',
  `paths` varchar(2000) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance` (
  `id` bigint(20) NOT NULL,
  `name` varchar(45) DEFAULT NULL,
  `score` int(11) DEFAULT '0',
  `short_name` varchar(45) DEFAULT NULL,
  `need_verify` tinyint(4) DEFAULT '0',
  `announce` varchar(2000) CHARACTER SET utf8 DEFAULT NULL,
  `language` int(11) DEFAULT NULL,
  `create_time` int(10) DEFAULT NULL,
  `flag` varchar(100) CHARACTER SET utf8 DEFAULT NULL,
  `flag_buff_icon` VARCHAR(100) NULL DEFAULT NULL,
  `tax` varchar(100) CHARACTER SET utf8 NOT NULL DEFAULT '',
  `tax_food` int(11) NOT NULL DEFAULT '0',
  `tax_oil` int(11) NOT NULL DEFAULT '0',
  `tax_iron` int(11) NOT NULL DEFAULT '0',
  `tax_rare_earth` int(11) NOT NULL DEFAULT '0',
  `tax_mojo` int(11) NOT NULL DEFAULT '0',
  `custom_flag` bigint(20) DEFAULT '0',
  `custom_flag_effect` int(11) DEFAULT '0',
  `recommend_tech` int(11) NOT NULL DEFAULT '0',
  `last_territory_reward_time` bigint(20) NOT NULL DEFAULT '0',
  `approve_flag` bigint(20) NOT NULL DEFAULT '0',
  `need_approve` tinyint(4) NOT NULL DEFAULT '0',
  `upload_user` bigint(20) NOT NULL DEFAULT '0',
  `min_power` bigint(20) NOT NULL DEFAULT '0',
  `min_user_level` int(11) NOT NULL DEFAULT '0',
  `min_city_level` int(11) NOT NULL DEFAULT '0',
  `change_relation_times` int(11) NOT NULL DEFAULT '0',
  `last_change_relation_time` bigint(20) NOT NULL DEFAULT '0',
  `raid_open` tinyint(4) DEFAULT '0',
  `raid_last_open_time` bigint(20) DEFAULT '0',
  `raid_last_finish_time` bigint(20) DEFAULT '0',
  `raid_times` int(11) DEFAULT '0',
  `raid_pass_ids` varchar(5000) CHARACTER SET utf8 NOT NULL,
  `recommend_skill` int(11) DEFAULT '0',
  `task_score_num` int(11) DEFAULT '0',
  `task_score_reward` tinyint(4) DEFAULT '0',
  `task_city_num` int(11) DEFAULT '0',
  `task_city_reward` tinyint(4) DEFAULT '0',
  `task_flag_num` int(11) DEFAULT '0',
  `task_flag_reward` tinyint(4) DEFAULT '0',
  `alli_mission_refresh_time` int(11) NOT NULL DEFAULT '0',
  `alli_mission_open` tinyint(1) DEFAULT '0',
  `treasure_use_time` int(11) NOT NULL DEFAULT '0',
  `treasure_use_count` int(11) NOT NULL DEFAULT '0',
  `guarantee_time` bigint(20) DEFAULT '0',
  `init_stage_task` int(11) NOT NULL DEFAULT '0',
  `flag_init_time` bigint(20) DEFAULT '0',
  `flag_next_time` bigint(20) DEFAULT '0',
  `ant` INT(11) DEFAULT '0',
  `daily_create_group_chat_count` int default 0,
  `last_create_group_chat_time` int default 0,
  `last_popularity_month_reward_time` bigint(20) DEFAULT 0 COMMENT '上一次联盟月度声望发奖时间',
  `month_popularity` int(11) DEFAULT 0 COMMENT '联盟月度声望',
  `year_popularity` int(11) DEFAULT 0 COMMENT '联盟年度声望',
  `super_carnival_seize_hall_attack_clock` int(11) DEFAULT '-1' COMMENT '激战争夺殿进攻时间点',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `alliance_boss_flag_bak` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT '0',
  `node_id` int(11) DEFAULT '0',
  `demolished` tinyint(4) DEFAULT '0',
  `rebuild_cd` int(11) DEFAULT '0',
  `hp` int(11) DEFAULT '0',
  `start_burn_time` int(11) DEFAULT '0',
  `burning` tinyint(4) DEFAULT '0',
  `finish_burn_time` int(11) DEFAULT '0',
  `attackers` varchar(255) DEFAULT NULL,
  `battle_id` bigint(20) DEFAULT '0',
  `start_recover_time` int(11) DEFAULT '0',
  `finish_time` int(11) NOT NULL DEFAULT '0',
  `start_time` int(11) NOT NULL DEFAULT '0',
  `recovering` tinyint(3) DEFAULT '0',
  `in_alliance_boss` tinyint(3) NOT NULL DEFAULT '0',
  `bak_time` int(11) NOT NULL DEFAULT '0',
  `alliance_boss_troop_id` bigint(20) unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_boss_global_state` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  `reward_time` bigint(20) DEFAULT NULL,
  `send_reward` tinyint(4) DEFAULT NULL,
  `has_send_unopen_mail` tinyint(3) unsigned DEFAULT '0',
  `final_wave_alliance` bigint(20) DEFAULT '0' COMMENT '本周第一个通关的联盟',
  `final_wave_time` bigint(20) DEFAULT '0' COMMENT '本周第一个通关联盟的通关时间',
  `final_wave_week_count` int(11) DEFAULT '-1' COMMENT '本周前通关的周数',
  `increase_rate` int(11) DEFAULT '-1' COMMENT '本期的加成数值',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_boss_mail_pve` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `soul` int(5) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `death_solider` int(5) DEFAULT '0',
  `wounded_solider` int(5) DEFAULT '0',
  `kill_solider` int(5) DEFAULT '0',
  `survival_solider` int(5) DEFAULT '0',
  `total_power` int(5) DEFAULT '0',
  `lose_power` int(5) DEFAULT '0',
  `loc_gid` int(5) DEFAULT '0',
  `loc_x` int(5) NOT NULL,
  `loc_y` int(5) NOT NULL,
  `loc_level` int(5) DEFAULT '0',
  `node_loss` int(5) DEFAULT '0',
  `node_left_solider` int(5) DEFAULT '0',
  `first_kill_rewards` varchar(1000) NOT NULL DEFAULT '',
  `ext_rewards` varchar(1000) NOT NULL,
  `visit_success` tinyint(1) NOT NULL DEFAULT '1',
  `user_id` bigint(20) DEFAULT NULL,
  `monster_level` int(5) DEFAULT '0',
  `attackers_tech` varchar(1000) NOT NULL DEFAULT '',
  `xp` int(20) NOT NULL DEFAULT '0',
  `wave` int(10) unsigned NOT NULL,
  `dps` int(10) unsigned NOT NULL,
  `score` int(10) unsigned NOT NULL,
  `total_score` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_boss_npc` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `global_state_id` bigint(20) unsigned NOT NULL,
  `gid` int(10) unsigned NOT NULL,
  `level` int(10) unsigned NOT NULL,
  `node_id` bigint(20) unsigned NOT NULL,
  `fight_count` int(10) unsigned NOT NULL,
  `soldiers` varchar(1200) NOT NULL,
  `create_time` bigint(20) unsigned NOT NULL,
  `init_time` bigint(20) unsigned NOT NULL,
  `state` tinyint(3) unsigned NOT NULL,
  `alliance_id` bigint(20) unsigned NOT NULL,
  `wave` int(10) unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `global_state_id` (`global_state_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_boss_state` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) unsigned NOT NULL,
  `global_state_id` bigint(20) unsigned NOT NULL COMMENT '全局ID，确认是哪一期',
  `start_time` bigint(20) unsigned NOT NULL,
  `end_time` bigint(20) unsigned NOT NULL,
  `wave` int(10) unsigned NOT NULL,
  `state` tinyint(3) unsigned NOT NULL,
  `is_send_reward` tinyint(3) unsigned NOT NULL,
  `score` int(10) unsigned NOT NULL COMMENT '联盟积分',
  `boss_node_id` bigint(20) unsigned NOT NULL,
  `next_wave_time` bigint(20) unsigned NOT NULL,
  `current_wave` tinyint(4) DEFAULT '-1',
  `pass_all` tinyint(4) DEFAULT '0' COMMENT '联盟是否消灭了所有敌人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `alliance_id` (`alliance_id`,`global_state_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_building` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT '0',
  `node_id` int(11) DEFAULT '0',
  `last_attacker` bigint(20) NOT NULL DEFAULT '0',
  `demolished` tinyint(4) DEFAULT '0',
  `rebuild_cd` int(11) DEFAULT '0',
  `hp` int(11) DEFAULT '0',
  `start_burn_time` int(11) DEFAULT '0',
  `burning` tinyint(4) DEFAULT '0',
  `finish_burn_time` int(11) DEFAULT '0',
  `attackers` text,
  `battle_id` bigint(20) DEFAULT '0',
  `start_recover_time` int(11) DEFAULT '0',
  `finish_time` int(11) NOT NULL DEFAULT '0',
  `start_time` int(11) NOT NULL DEFAULT '0',
  `recovering` tinyint(3) DEFAULT '1',
  `in_alliance_boss` bigint(20) unsigned DEFAULT '0',
  `expired_time` INT(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_chat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `send_time` int(11) NOT NULL DEFAULT '0',
  `text_id` bigint(20) NOT NULL,
  `type` int(5) NOT NULL,
  `at_user_id` bigint(20) NOT NULL DEFAULT '0',
  `alli_battle_report_info` varchar(5000) DEFAULT NULL,
  `alli_skill_chief` bigint(20) DEFAULT '0',
  `alli_skill_gid` int(11) DEFAULT '0',
  `alli_skill_level` int(11) DEFAULT '0',
  `target_gid` int(11) DEFAULT '0',
  `summon_monster_gid` int(11) DEFAULT '0',
  `summon_monster_level` int(11) DEFAULT '0',
  `summon_monster_node` bigint(20) DEFAULT '0',
  `alli_skill_kick_user` varchar(5000) DEFAULT '',
  `share_pos` varchar(2000) DEFAULT '',
  `share_x` int(11) DEFAULT '0',
  `share_y` int(11) DEFAULT '0',
  `share_gid` int(11) DEFAULT '0',
  `share_server_id` int(11) DEFAULT '0',
  `dismiss_name` varchar(100) DEFAULT '',
  `dismiss_x` int(11) DEFAULT '0',
  `dismiss_y` int(11) DEFAULT '0',
  `equip_gid` int(11) DEFAULT '0',
  `equip_level` int(11) DEFAULT '0',
  `summon_monster_res` varchar(100) DEFAULT '',
  `equip_excellent_gid` int(11) DEFAULT '0',
  `equip_excellent_value` int(11) DEFAULT '0',
  `equip_strength_lvl` int(11) DEFAULT '0',
  `hero_gid` int(11) DEFAULT '0',
  `hero_star` int(11) DEFAULT '0',
  `abct` int(11) DEFAULT '0',
  `abcs1` varchar(100) DEFAULT '',
  `gif` int(10) DEFAULT '0',
  `city_war_point` int(11) DEFAULT '-1',
  `v1` text,
  `v2` varchar(1000) DEFAULT NULL,
  `v3` varchar(1000) DEFAULT NULL,
  `v4` varchar(100) DEFAULT '',
  `v5` varchar(100) DEFAULT '',
  `share_hero` varchar(2000) DEFAULT '',
  `diamonds` varchar(30) NOT NULL DEFAULT '',
  `share_troop_id` bigint(20) DEFAULT '0' COMMENT '集结分享的pvp信息的id',
  `is_cross_war` tinyint(4) DEFAULT '0' COMMENT '是否为跨服的集结',
  `assessed_power` int(11) DEFAULT '0' COMMENT '战力评价分享，综合评分',
  `part_power` varchar(500) DEFAULT '' COMMENT '战力评价分享，各部分评分',
  `building_power` varchar(500) DEFAULT '' COMMENT '战力评价分享，建筑细分评分',
  `equip_power` varchar(500) DEFAULT '' COMMENT '战力评价分享，装备细分评分',
  `titan_power` varchar(500) DEFAULT '' COMMENT '战力评价分享，泰坦细分评分',
  `zombie_power` varchar(500) DEFAULT '' COMMENT '战力评价分享，生化细分评分',
  `hero_power` varchar(500) DEFAULT '' COMMENT '战力评价分享，副官细分评分',
  `fighter_power` varchar(500) DEFAULT '' COMMENT '战力评价分享，战机细分评分',
  `emoji` int(11) DEFAULT '0',
  `sur_share_id` bigint(20) DEFAULT '-1',
  `unrivaled_monthly_score` int(11) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_chat_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` text CHARACTER SET utf8,
  `zh_TW` text CHARACTER SET utf8,
  `en_US` text CHARACTER SET utf8,
  `zh_HK` text CHARACTER SET utf8,
  `jp_JP` text,
  `ko_KR` text,
  `default_lan` tinyint(4) DEFAULT '0',
  `de` text,
  `ar` text,
  `nl` text,
  `fr` text,
  `es` text,
  `pt` text,
  `ru` text,
  `indo` text,
  `th` text,
  `VN` text,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `alliance_donate_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `donate_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING HASH
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_flag_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_group` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(1000) NOT NULL,
  `alliance_id` bigint(20) NOT NULL,
  `create_user` bigint(20) NOT NULL,
  `create_time` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `members` text,
  `last_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id_normal` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_item_target` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_item_tip` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT '0',
  `time` int(11) DEFAULT '0',
  `type` int(11) DEFAULT '0',
  `int_value1` int(11) DEFAULT NULL,
  `int_value2` int(11) DEFAULT NULL,
  `int_value3` int(11) DEFAULT NULL,
  `int_value4` int(11) DEFAULT NULL,
  `long_value1` bigint(20) DEFAULT NULL,
  `long_value2` bigint(20) DEFAULT NULL,
  `string_value1` varchar(500) DEFAULT NULL,
  `string_value2` varchar(500) DEFAULT NULL,
  `string_value3` varchar(500) DEFAULT NULL,
  `string_value4` varchar(500) DEFAULT NULL,
  `bool_value1` tinyint(4) DEFAULT '0',
  `play_back_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_member` (
  `user_id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `member_rank` int(11) DEFAULT NULL,
  `join_time` int(11) DEFAULT '0',
  `officer` int(11) DEFAULT '0',
  `last_view_agenda_time` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_member_request` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `request_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_mission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `valid` tinyint(1) DEFAULT '0',
  `current_num` bigint(20) DEFAULT '0',
  `target1` bigint(20) DEFAULT '0',
  `target2` bigint(20) DEFAULT '0',
  `target3` bigint(20) DEFAULT '0',
  `signin_users` varchar(2000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_mission_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `reward1` tinyint(1) DEFAULT '0',
  `reward2` tinyint(1) DEFAULT '0',
  `reward3` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_raid` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT '0',
  `group_id` int(11) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `finish_time` bigint(11) DEFAULT '0',
  `status` int(11) DEFAULT '0',
  `win` tinyint(4) DEFAULT '0',
  `node_id` int(11) DEFAULT '0',
  `settle` tinyint(4) DEFAULT '0',
  `win_count` int(11) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `current_map` int(11) DEFAULT NULL,
  `passed_map_id` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_raid_army` (
  `user_id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `raid_id` bigint(20) NOT NULL DEFAULT '0',
  `garrison_soldier` varchar(5000) DEFAULT NULL,
  `wounded_soldier` varchar(5000) DEFAULT NULL,
  `treatment_soldier` varchar(5000) DEFAULT NULL,
  `battle_techs` varchar(5000) DEFAULT NULL,
  `finish_time` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `titan_battle_info` varchar(1000) DEFAULT NULL COMMENT '战斗引擎需要战斗信息',
  `fighter_tech` text NULL,
  `fighter_battle_info` text NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_raid_flag_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT '0',
  `raid_id` bigint(20) DEFAULT '0',
  `user_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `protect` tinyint(4) DEFAULT '0',
  `settle` tinyint(4) DEFAULT '0',
  `kill_map` varchar(5000) NOT NULL,
  `win_count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_relation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `target_alliance_id` bigint(20) DEFAULT NULL,
  `relation` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_relation_request` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `target_alliance_id` bigint(20) DEFAULT '0',
  `relation` int(11) DEFAULT '0',
  `apply_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_share` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `sender_id` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `mail_data` longtext,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=COMPACT;

CREATE TABLE `alliance_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `xp` int(11) DEFAULT NULL,
  `finish_time` int(11) DEFAULT '0',
  `status` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_tax_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL,
  `tax_user_id` bigint(20) NOT NULL,
  `tax_user_name` varchar(255) NOT NULL,
  `tax_alliance_id` bigint(20) DEFAULT NULL,
  `tax_alliance_name` varchar(255) DEFAULT NULL,
  `gid` int(11) NOT NULL,
  `count` int(11) NOT NULL,
  `time` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=COMPACT;

CREATE TABLE `alliance_tech` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `xp` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `alliance_id` (`alliance_id`,`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `allivs_flag_alliance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(11) DEFAULT '0',
  `alliance_id` bigint(11) DEFAULT '0',
  `joined` tinyint(4) DEFAULT '0',
  `stage32` tinyint(4) DEFAULT '0',
  `stage16` tinyint(4) DEFAULT '0',
  `stage8` tinyint(4) DEFAULT '0',
  `stage4` tinyint(4) DEFAULT '0',
  `stage2` tinyint(4) DEFAULT '0',
  `stage1` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `allivs_flag_bet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(11) DEFAULT '0',
  `user_id` bigint(11) DEFAULT '0',
  `round_id` bigint(11) DEFAULT '0',
  `status` int(10) DEFAULT '0',
  `settle` tinyint(4) DEFAULT '0',
  `mojo` int(10) DEFAULT '0',
  `create_time` bigint(11) DEFAULT '0',
  `ret_mojo` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `allivs_flag_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(11) DEFAULT '0',
  `user_id` bigint(11) DEFAULT '0',
  `bet16` tinyint(4) DEFAULT '0',
  `bet8` tinyint(4) DEFAULT '0',
  `bet4` tinyint(4) DEFAULT '0',
  `bet2` tinyint(4) DEFAULT '0',
  `bet1` tinyint(4) DEFAULT '0',
  `settle32` tinyint(4) DEFAULT '0',
  `settle16` tinyint(4) DEFAULT '0',
  `settle8` tinyint(4) DEFAULT '0',
  `settle4` tinyint(4) DEFAULT '0',
  `settle2` tinyint(4) DEFAULT '0',
  `settle1` tinyint(4) DEFAULT '0',
  `alliance_id` bigint(11) DEFAULT '0',
  `final_reward` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `allivs_flag_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(11) DEFAULT '0',
  `start` tinyint(4) DEFAULT '0',
  `cancel` tinyint(4) DEFAULT '0',
  `stage32` tinyint(4) DEFAULT '0',
  `stage1` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `appsflyer_info` (
  `user_id` bigint(20) NOT NULL,
  `appsflyer_device_id` varchar(100) DEFAULT NULL,
  `install_time` varchar(45) DEFAULT NULL,
  `media_source` varchar(45) DEFAULT NULL,
  `platform` varchar(45) DEFAULT NULL,
  `af_channel` varchar(45) DEFAULT NULL,
  `agency` varchar(45) DEFAULT NULL,
  `timestamp` int(11) DEFAULT NULL,
  `advertising_id` varchar(100) DEFAULT NULL,
  `country_code` varchar(45) DEFAULT NULL,
  `fb_campaign_name` varchar(500) DEFAULT NULL,
  `fb_adset_name` varchar(500) DEFAULT NULL,
  `fb_adgroup_name` varchar(500) DEFAULT NULL,
  `campaign` varchar(500) DEFAULT NULL,
  `af_siteid` varchar(2000) DEFAULT NULL,
  `campaign_id` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `timestamp` (`timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `ban_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `ban_user_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `battle_field_replay` (
  `war_id` bigint(20) unsigned NOT NULL,
  `start_time` bigint(20) unsigned NOT NULL,
  `finish_time` bigint(20) unsigned NOT NULL,
  `attack_alliance` varchar(400) NOT NULL,
  `defence_alliance` varchar(400) NOT NULL,
  `attack_users` varchar(1000) NOT NULL,
  `defence_users` varchar(1000) NOT NULL,
  `configs` varchar(4000) NOT NULL,
  `nodes` varchar(4000) NOT NULL,
  `war_type` int(11) DEFAULT '0',
  `total_stage` int(11) DEFAULT NULL,
  PRIMARY KEY (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `battle_field_replay_record` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) unsigned NOT NULL,
  `record` varchar(2000) NOT NULL,
  `time` bigint(20) unsigned NOT NULL,
  `map_offset` int(10) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `battle_field_replay_scene` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) unsigned NOT NULL,
  `map_offset` int(10) unsigned NOT NULL,
  `configs` text,
  `nodes` text,
  PRIMARY KEY (`id`),
  KEY `war_index` (`war_id`,`map_offset`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `battle_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` int(11) DEFAULT NULL,
  `end_time` int(11) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `data` longtext,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `broadcast_mail` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_id` bigint(20) NOT NULL,
  `mail_type` int(11) NOT NULL,
  `send_time` int(11) NOT NULL,
  `start_time` int(11) NOT NULL,
  `end_time` int(11) NOT NULL,
  `title` bigint(20) NOT NULL,
  `content` bigint(20) NOT NULL,
  `reward` varchar(4000) DEFAULT NULL,
  `level_reward` varchar(4000) DEFAULT NULL,
  `sys_mail_id` bigint(20) DEFAULT '0',
  `upgrade_url` varchar(3000) DEFAULT NULL,
  `link_urls` varchar(3000) DEFAULT NULL,
  `target_channel` varchar(1000) DEFAULT NULL,
  `target_country` varchar(500) DEFAULT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `regist_day` int(11) NOT NULL DEFAULT '0',
  `forever` tinyint(1) NOT NULL DEFAULT '0',
  `sub_channel` varchar(2000) DEFAULT '',
  `photo_banner` varchar(500) DEFAULT '',
  `photo_content` varchar(500) DEFAULT '',
  `castle_lv1` int DEFAULT '-1',
  `castle_lv2` int DEFAULT '999',
  `ext_data` varchar(3000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `admin_id` (`admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `camp` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `gid` int(11) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `demolished` tinyint(4) DEFAULT '0',
  `rebuild_cd` int(11) DEFAULT '0',
  `food` bigint(20) DEFAULT '0',
  `wood` bigint(20) DEFAULT '0',
  `iron` bigint(20) DEFAULT '0',
  `stone` bigint(20) DEFAULT '0',
  `soldier_map` varchar(1200) DEFAULT NULL,
  `start_time` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `hp` int(11) DEFAULT '0',
  `burning` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `city_buff` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `expire_time` bigint(20) DEFAULT NULL,
  `default_skin` tinyint(1) DEFAULT '0',
  `permanent_skin` tinyint(1) DEFAULT '0',
  `from_user_name` varchar(100) DEFAULT NULL,
  `from_alliance_name` varchar(100) DEFAULT NULL,
  `effect_value` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `client_error` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `data` longtext,
  `time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`),
   KEY `t` (`time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `con_test` (
  `a` char(1) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_cycle_group_act_rank_board` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `num` int(11) NOT NULL,
  `group_id` bigint(20) NOT NULL,
  `type` int(11) NOT NULL,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `score` int(11) NOT NULL,
  `status` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `g_id` (`group_id`),
  KEY `t` (`type`),
  KEY `uid` (`user_id`),
  KEY `n` (`num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_cycle_group_act_user` (
  `user_id` bigint(20) NOT NULL,
  `icon` int(11) DEFAULT NULL,
  `name` varchar(45) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `city_level` int(11) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `alli_shot_name` varchar(45) DEFAULT NULL,
  `alliance_fag` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_kingdom_war_clear_blackland_flag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` int(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_kingdom_war_user_flag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` int(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cycle_activity` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cycle_group_act_rank_board` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `num` int(11) DEFAULT '0',
  `user_id` bigint(20) NOT NULL,
  `score` bigint(20) DEFAULT '0',
  `type` int(11) DEFAULT NULL,
  `value` varchar(5000) DEFAULT NULL,
  `rewards` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `draw_share` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `sender_id` bigint(20) DEFAULT NULL,
  `lucky` varchar(2000) DEFAULT '',
  `lucky_take` varchar(2000) DEFAULT '',
  `divine` varchar(2000) DEFAULT '',
  `divine_take` varchar(2000) DEFAULT '',
  `send_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `equip_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `diamond0` int(11) NOT NULL DEFAULT '0',
  `diamond1` int(11) NOT NULL DEFAULT '0',
  `diamond2` int(11) NOT NULL DEFAULT '0',
  `wear` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `help_request` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `type` tinyint(4) DEFAULT NULL,
  `building_id` bigint(20) DEFAULT NULL,
  `value1` int(11) DEFAULT '0',
  `value2` int(11) DEFAULT '0',
  `helped_count` int(11) DEFAULT '0',
  `total_count` int(11) DEFAULT '0',
  `helpers` varchar(1000) DEFAULT NULL,
  `building_gid` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `building` (`building_id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `ios_apn` (
  `id` bigint(20) NOT NULL,
  `apn_token` varchar(100) DEFAULT NULL,
  `gcm_token` varchar(500) DEFAULT NULL,
  `sync` tinyint(4) NOT NULL DEFAULT '0',
  `huawei_token` varchar(1000) DEFAULT '',
  `ge_tui_token` varchar(1000) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `apn_token` (`apn_token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `item_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `expire_time` int(11) DEFAULT '0' COMMENT '道具过期时刻,单位是秒,如果大于0表示该字段有效',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='	';

CREATE TABLE `kill_npc6_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `killers` varchar(2000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) NOT NULL,
  `king_id` bigint(20) NOT NULL,
  `king_name` varchar(255) DEFAULT '',
  `kingdom_name_time` int(11) DEFAULT '0',
  `kingdom_flag` int(11) DEFAULT '0',
  `resource_gid` int(11) DEFAULT '0',
  `resource_time` int(11) DEFAULT '0',
  `packages` varchar(1000) NOT NULL DEFAULT '',
  `king_time` int(11) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `kingdom_name` varchar(255) DEFAULT NULL,
  `queen` tinyint(1) DEFAULT '0',
  `cross_war` tinyint(4) DEFAULT '0',
  `cross_war_result` int(11) DEFAULT '0',
  `cross_war_attack_server_id` int(11) DEFAULT '0',
  `cross_war_defend_server_id` int(11) DEFAULT '0',
  `cross_war_attack_win_alliance_id` int(11) DEFAULT '0',
  `cross_war_defend_win_alliance_id` int(11) DEFAULT '0',
  `kingdom_style` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `war_id` (`war_id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `king_id` (`king_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_log` (
  `war_id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `chief_id` bigint(20) NOT NULL DEFAULT '0',
  `appointment_time` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_member` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  `appointment_time` int(11) NOT NULL DEFAULT '0',
  `wait_list` varchar(500) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_member_request` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT NULL,
  `gid` int(10) DEFAULT NULL,
  `last_reset_time` bigint(20) DEFAULT NULL,
  `candidate_num` int(10) DEFAULT NULL,
  `candidate_list` varchar(3000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_package_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  `use_time` int(11) NOT NULL DEFAULT '0',
  `helper` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_war` (
  `id` int(11) NOT NULL,
  `crown_march_time` varchar(45) DEFAULT NULL,
  `status` tinyint(2) DEFAULT NULL,
  `kingdom_node_time` int(11) DEFAULT NULL,
  `crown_fight_time` int(11) DEFAULT NULL,
  `crown_alliance_id` bigint(20) DEFAULT NULL,
  `win_alliance_id` bigint(20) DEFAULT NULL,
  `crown_march_troop_id` bigint(20) DEFAULT NULL,
  `scores` varchar(400) DEFAULT NULL,
  `finish_war_time` int(11) DEFAULT '0',
  `last_kingdom_info` bigint(20) DEFAULT '0',
  `cross_war_id` bigint(20) DEFAULT '0',
  `send_reward` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `laba_activity` (
  `activity_id` bigint(20) NOT NULL,
  `mojo` int(11) NOT NULL,
  `history_reward` int(11) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `legend_war_first_join` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `joined1` tinyint(1) NOT NULL DEFAULT '0',
  `joined2` tinyint(1) NOT NULL DEFAULT '0',
  `joined3` tinyint(1) NOT NULL DEFAULT '0',
  `joined4` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `legend_war_free_join` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `joined` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `login_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `first_login_time` bigint(20) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `server_id` int(11) DEFAULT '0',
  `login_count` int(11) DEFAULT NULL,
  `login_date` varchar(8) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `login_date` (`login_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_achieve` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `star` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_activity` (
  `id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_unique` (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_activity_monster` (
  `id` bigint(20) unsigned NOT NULL,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `win` tinyint(3) unsigned NOT NULL,
  `play_back_id` bigint(20) unsigned NOT NULL,
  `death_solider` int(10) unsigned NOT NULL,
  `wounded_solider` int(10) unsigned NOT NULL,
  `kill_solider` int(10) unsigned NOT NULL,
  `survival_solider` int(10) unsigned NOT NULL,
  `total_power` int(10) unsigned NOT NULL,
  `lose_power` int(10) unsigned NOT NULL,
  `loc_gid` int(10) unsigned NOT NULL,
  `server_id` INT(11) DEFAULT 0 NOT NULL,
  `loc_x` int(10) unsigned NOT NULL,
  `loc_y` int(10) unsigned NOT NULL,
  `monster_level` int(10) unsigned NOT NULL,
  `dps` bigint(20) unsigned NOT NULL,
  `boss_left_hp` int(10) unsigned NOT NULL,
  `boss_total_hp` int(10) unsigned NOT NULL,
  `damage_persent` int(10) unsigned NOT NULL,
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_activity_monster_killed` (
  `id` bigint(20) unsigned NOT NULL,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `has_alliance` tinyint(3) unsigned DEFAULT '0',
  `monster_gid` int(10) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alli_skill_act` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `leader_name` varchar(500) DEFAULT NULL,
  `skill_gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `target_gid` int(11) DEFAULT '0',
  `dname` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alli_task` (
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

CREATE TABLE `mail_alliance_boss_open` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `type` int(10) unsigned DEFAULT '0',
  `open_user` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_boss_pve` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `soul` int(5) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `death_solider` int(5) DEFAULT '0',
  `wounded_solider` int(5) DEFAULT '0',
  `kill_solider` int(5) DEFAULT '0',
  `survival_solider` int(5) DEFAULT '0',
  `total_power` int(5) DEFAULT '0',
  `lose_power` int(5) DEFAULT '0',
  `loc_gid` int(5) DEFAULT '0',
  `server_id` INT(11) DEFAULT 0 NOT NULL,
  `loc_x` int(5) NOT NULL,
  `loc_y` int(5) NOT NULL,
  `loc_level` int(5) DEFAULT '0',
  `node_loss` int(5) DEFAULT '0',
  `node_left_solider` int(5) DEFAULT '0',
  `first_kill_rewards` varchar(255) NOT NULL DEFAULT '',
  `ext_rewards` varchar(255) NOT NULL,
  `visit_success` tinyint(1) NOT NULL DEFAULT '1',
  `user_id` bigint(20) DEFAULT NULL,
  `monster_level` int(5) DEFAULT '0',
  `attackers_tech` varchar(2000) NOT NULL DEFAULT '',
  `xp` int(10) NOT NULL DEFAULT '0',
  `wave` int(10) unsigned NOT NULL,
  `dps` bigint(10) unsigned NOT NULL,
  `score` int(10) unsigned NOT NULL,
  `total_score` int(10) unsigned NOT NULL,
  `boss_gid` int(10) unsigned NOT NULL,
  `defencers` longtext,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_boss_rank` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `alliance_id` bigint(20) unsigned DEFAULT '0',
  `rank` int(11) DEFAULT '0',
  `wave` tinyint(4) DEFAULT '-1',
  `score` int(10) unsigned DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_boss_user_rank` (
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
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_boss_user_score` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `alliance_id` bigint(20) unsigned NOT NULL,
  `alliance_score` int(10) unsigned NOT NULL,
  `wave` tinyint(4) NOT NULL,
  `score` int(10) unsigned NOT NULL,
  `close_type` tinyint(3) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_building_construct` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `lvl` int(10) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_building_destroy` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` int(5) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `lvl` int(10) DEFAULT '0',
  `attackers` varchar(255) DEFAULT '',
  `play_back_id` bigint(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_change_name` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `chief_id` bigint(20) DEFAULT NULL,
  `chief_name` varchar(255) DEFAULT NULL,
  `full_name` varchar(255) DEFAULT NULL,
  `short_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=COMPACT;

CREATE TABLE `mail_alliance_depot` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(255) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_flag_pvp_protect` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_invite` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(5) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `alliance` (`alliance_id`,`receiver`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_kickout` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(5) DEFAULT '0',
  `manager_id` bigint(20) DEFAULT '0',
  `manager_rank` int(20) DEFAULT '5',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_officer` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT '0',
  `officer_gid` int(11) DEFAULT '0',
  `appointment` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_package_payment` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `alliance_short_name` varchar(255) DEFAULT '',
  `alliance_full_name` varchar(255) DEFAULT '',
  `package_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_raid_open` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `open_user` varchar(1000) NOT NULL DEFAULT '',
  `raid_id` bigint(20) NOT NULL DEFAULT '0',
  `conf_id` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_raid_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `raid_id` bigint(20) DEFAULT '0',
  `conf_id` int(11) DEFAULT '0',
  `node_id` int(11) DEFAULT '0',
  `start_time` bigint(20) NOT NULL DEFAULT '0',
  `end_time` bigint(20) NOT NULL DEFAULT '0',
  `win` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_raid_start` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_relation` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `alliance_a` bigint(20) DEFAULT '0',
  `alliance_b` bigint(20) DEFAULT '0',
  `relation` int(10) DEFAULT '0',
  `old_relation` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_territory` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(255) DEFAULT NULL,
  `territory` int(11) DEFAULT NULL,
  `alliance_short_name` varchar(255) NOT NULL DEFAULT '',
  `alliance_full_name` varchar(255) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_allivs_apply` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `war_index` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_allivs_bet` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `win` tinyint(4) DEFAULT '0',
  `support_str` varchar(5000) DEFAULT NULL,
  `oppose_str` varchar(5000) DEFAULT NULL,
  `bet_type` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_allivs_info` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `notice_type` int(11) DEFAULT '0',
  `war_index` int(11) DEFAULT '0',
  `winner` varchar(1000) DEFAULT NULL,
  `war_group` int(11) DEFAULT '0',
  `max_server` int(11) DEFAULT '0',
  `min_server` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_allivs_join` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_allivs_kick` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `war_index` int(11) DEFAULT '0',
  `war_group` int(11) DEFAULT '0',
  `max_server` int(11) DEFAULT '0',
  `min_server` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_allivs_stage` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `promoted` tinyint(4) DEFAULT '0',
  `stage` int(11) DEFAULT NULL,
  `lost_str` varchar(5000) DEFAULT NULL,
  `win_str` varchar(5000) DEFAULT NULL,
  `war_index` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_attack_city_fail` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `target_user_id` int(5) DEFAULT '0',
  `target_custom_icon` int(5) DEFAULT '0',
  `target_system_icon` int(5) DEFAULT '0',
  `target_user_name` varchar(255) DEFAULT '',
  `target_alliance_id` int(5) DEFAULT '0',
  `target_alliance_short_name` varchar(255) DEFAULT '',
  `node_id` int(5) DEFAULT '0',
  `reason` int(5) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_badge_open` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_co` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `mail_type` int(5) NOT NULL,
  `can_reward` tinyint(1) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `collect` INT(10) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_create_alliance_flag` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `lvl` int(10) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `creator_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_kingdom_war_declare` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `attack_server_id` int(10) NOT NULL DEFAULT '0',
  `defend_server_id` int(10) NOT NULL DEFAULT '0',
  `attack_str` varchar(5000) DEFAULT NULL,
  `defend_str` varchar(5000) DEFAULT NULL,
  `war_time` int(10) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_kingdom_war_kickoutblankland` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_kingdom_war_occupy_end` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `occupy_type` int(10) NOT NULL DEFAULT '0',
  `occupier_str` varchar(5000) DEFAULT NULL,
  `alli_str` varchar(5000) DEFAULT NULL,
  `enemy_str` varchar(5000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_kingdom_war_remind` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `attack_server_id` int(10) NOT NULL DEFAULT '0',
  `defend_server_id` int(10) NOT NULL DEFAULT '0',
  `attack_str` varchar(5000) DEFAULT NULL,
  `defend_str` varchar(5000) DEFAULT NULL,
  `war_time` int(10) NOT NULL DEFAULT '0',
  `attack_alli_str` varchar(5000) DEFAULT NULL,
  `defend_alli_str` varchar(5000) DEFAULT NULL,
  `server_id` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_kingdom_war_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `attack_server_id` int(10) NOT NULL DEFAULT '0',
  `defend_server_id` int(10) NOT NULL DEFAULT '0',
  `attack_str` varchar(5000) DEFAULT NULL,
  `defend_str` varchar(5000) DEFAULT NULL,
  `win` tinyint(4) DEFAULT '0',
  `xp` int(10) NOT NULL DEFAULT '0',
  `win_str` varchar(5000) DEFAULT NULL,
  `server_id` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_war_declare` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `declare_id` bigint(20) NOT NULL DEFAULT '0',
  `attacker_info` longtext,
  `defender_info` longtext,
  `attack` tinyint(4) DEFAULT '0',
  `declare_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_war_guarantee` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT '0',
  `week` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_war_reminder` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `declare_id` bigint(20) NOT NULL DEFAULT '0',
  `attacker_info` longtext,
  `defender_info` longtext,
  `attack` tinyint(4) DEFAULT '0',
  `declare_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_war_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `declare_id` bigint(20) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `attacker_info` longtext,
  `defender_info` longtext,
  `win_alliance_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_cross_war_start` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_farm` (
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
  `node_level` int(5) DEFAULT '0',
  `node_gid` int(5) DEFAULT '0',
  `res_gid` int(5) DEFAULT '0',
  `farm` int(5) NOT NULL,
  `tax` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_group_chat` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `topic_id` varchar(20) DEFAULT NULL,
  `alliance_short_name` varchar(45) DEFAULT NULL,
  `group_id` bigint(20) NOT NULL DEFAULT '0',
  `leave_user` bigint(20) NOT NULL DEFAULT '0',
  `at_user_id` bigint(20) NOT NULL DEFAULT '0',
  `create_user` bigint(20) NOT NULL DEFAULT '0',
  `join_user` text NOT NULL,
  `members` text NOT NULL,
  `emoji` INT(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_hospital_full` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `capacity` int(10) DEFAULT '0',
  `wounded_to_death` int(10) DEFAULT '0',
  `massacre_to_death` int(10) DEFAULT '0',
  `hero_wound_to_death` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_invite_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `reward_type` int(10) DEFAULT '0',
  `invitee` longtext,
  `value1` int(10) DEFAULT '0',
  `value2` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_invitee_level` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `inviter_name` varchar(100) DEFAULT '',
  `level` int(5) DEFAULT '0',
  `inviter_server_id` int(10) unsigned DEFAULT '1',
  `is_pay` tinyint(3) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_join_or_create_alliance` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(5) DEFAULT '0',
  `alliance_short_name` varchar(255) DEFAULT '',
  `alliance_full_name` varchar(255) DEFAULT '',
  `alliance_flag` varchar(255) DEFAULT '',
  `alliance_announce` varchar(255) DEFAULT '',
  `language` int(5) DEFAULT '0',
  `creator` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_kingdom_crown` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `alliance_short_name` varchar(255) NOT NULL DEFAULT '',
  `alliance_full_name` varchar(255) NOT NULL DEFAULT '',
  `lost` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_kingdom_gift` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `king_id` bigint(255) DEFAULT NULL,
  `king_name` varchar(255) NOT NULL DEFAULT '',
  `gift_gid` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_kingdom_member` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `king_id` bigint(20) DEFAULT NULL,
  `king_name` varchar(255) NOT NULL DEFAULT '',
  `gid` int(11) DEFAULT '0',
  `buffs` varchar(1000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_kingdom_war_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `alliance_short_name` varchar(255) NOT NULL DEFAULT '',
  `alliance_full_name` varchar(255) NOT NULL DEFAULT '',
  `win` tinyint(1) DEFAULT '0',
  `score` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_lan_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `text_id` bigint(20) DEFAULT NULL,
  `lan` int(11) DEFAULT NULL,
  `text` text,
  PRIMARY KEY (`id`),
  KEY `text_id` (`text_id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `mail_legendwar` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `category` int(11) DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `kingdoms` varchar(2000) DEFAULT '',
  `status` bigint(20) NOT NULL DEFAULT '0',
  `task_gid` bigint(20) NOT NULL DEFAULT '0',
  `relam_score` bigint(20) NOT NULL DEFAULT '0',
  `alli_score` bigint(20) NOT NULL DEFAULT '0',
  `user_score` bigint(20) NOT NULL DEFAULT '0',
  `rank` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_move_city` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `old_node` bigint(20) DEFAULT '0',
  `new_node` bigint(20) DEFAULT '0',
  `def_alliance` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_npc4_success` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `node_id` int(5) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `total_data` varchar(2000) DEFAULT '',
  `self_data` varchar(2000) DEFAULT '',
  `level_data` varchar(2000) DEFAULT '',
  `attack_type` int(11) NOT NULL DEFAULT '0',
  `attack_rem_gid` int(11) DEFAULT '0',
  `attack_rem_level` int(11) DEFAULT '0',
  `attack_rem_win` tinyint(1) DEFAULT '0',
  `xp` int(11) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_open_server_act` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `all_finish` tinyint(1) DEFAULT '0',
  `group` int(10) DEFAULT '0',
  `star` int(10) DEFAULT '0',
  `target_num` int(10) DEFAULT '0',
  `progress` int(10) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `payment_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `payment_channel` varchar(45) DEFAULT NULL,
  `source_order_id` varchar(1000) DEFAULT NULL,
  `game_order_id` varchar(45) DEFAULT NULL,
  `currency_ammount` float DEFAULT NULL,
  `mojo` int(11) DEFAULT NULL,
  `free_mojo` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `order_create_time` bigint(20) DEFAULT NULL,
  `package_activity` bigint(20) DEFAULT NULL,
  `package_rewards` varchar(1000) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `source` varchar(45) DEFAULT NULL,
  `server_id` int(11) DEFAULT '0',
  `redeem` tinyint(1) DEFAULT '0',
  `item_mojo` int(11) DEFAULT '0',
  `type` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `user_level` int(11) DEFAULT '0',
  `group_id` varchar(500) DEFAULT NULL,
  `act_name` varchar(500) DEFAULT NULL,
  `ip` varchar(500) DEFAULT NULL,
  `device_id` varchar(500) DEFAULT NULL,
  `lucky_coins` int(11) NOT NULL DEFAULT '0' COMMENT '新转盘抽奖的代币礼包的硬币数',
  `free_lucky_coins` int(11) NOT NULL DEFAULT '0' COMMENT '新转盘抽奖的代币礼包的首充赠送的硬币数',
  `flame` INT NOT NULL DEFAULT 0,
  `free_flame` INT NOT NULL DEFAULT 0,
  `gm_flame` INT NOT NULL DEFAULT 0,
  `currency_ammount_new` FLOAT NULL,
  `display_currency` VARCHAR (200) NULL DEFAULT '',
  `local_currency_type` VARCHAR (200) NULL DEFAULT '',
  `local_currency_amount` float DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `source` (`source`),
  KEY `source_order_id` (`source_order_id`(255)),
  KEY `user_activity` (`user_id`, `package_activity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_pve` (
  `id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `soul` int(5) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `death_solider` int(5) DEFAULT '0',
  `wounded_solider` int(5) DEFAULT '0',
  `kill_solider` int(5) DEFAULT '0',
  `survival_solider` int(5) DEFAULT '0',
  `total_power` int(5) DEFAULT '0',
  `lose_power` int(5) DEFAULT '0',
  `loc_gid` int(5) DEFAULT '0',
  `server_id` INT(11) DEFAULT 0 NOT NULL,
  `loc_x` int(5) NOT NULL,
  `loc_y` int(5) NOT NULL,
  `loc_level` int(5) DEFAULT '0',
  `node_loss` int(5) DEFAULT '0',
  `node_left_solider` int(5) DEFAULT '0',
  `first_kill_rewards` varchar(1000) NOT NULL DEFAULT '',
  `ext_rewards` varchar(1000) NOT NULL,
  `visit_success` tinyint(1) NOT NULL DEFAULT '1',
  `user_id` bigint(20) DEFAULT NULL,
  `monster_level` int(5) DEFAULT '0',
  `attackers_tech` varchar(2000) NOT NULL DEFAULT '',
  `xp` int(20) NOT NULL DEFAULT '0',
  `pet_xp` int(11) DEFAULT '-1',
  `pve_chapter_gid` int(10) DEFAULT '0',
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

CREATE TABLE `mail_pvp` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `server_id` INT(11) DEFAULT 0 NOT NULL,
  `loc_x` int(5) DEFAULT '0',
  `loc_y` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `loc_gid` int(5) DEFAULT '0',
  `loc_lvl` int(5) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `total_res` varchar(1000) DEFAULT NULL,
  `attackers` longtext,
  `defenders` longtext,
  `quick_fight` tinyint(1) DEFAULT '0',
  `guardian_type` int(10) NOT NULL DEFAULT '0',
  `guardian_xp` int(10) NOT NULL DEFAULT '0',
  `show_guardian` tinyint(4) NOT NULL DEFAULT '0',
  `cur_hp` int(10) NOT NULL DEFAULT '0',
  `max_hp` int(10) NOT NULL DEFAULT '0',
  `burn_time` int(10) NOT NULL DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  `loc_alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `loc_alliance_flag` varchar(50) DEFAULT NULL,
  `loc_alliance_short_name` varchar(50) DEFAULT NULL,
  `loc_alliance_full_name` varchar(255) DEFAULT NULL,
  `sos` tinyint(1) DEFAULT '0',
  `pet_xp` int(10) DEFAULT '-1',
  `loc_pvp_user` varchar(2000) DEFAULT '',
  `loc_refugee_loss` int(10) DEFAULT '0',
  `loc_refugee_loss_limit` tinyint(1) DEFAULT '0',
  `loc_refugee_capacity` int(11) DEFAULT '0',
  `loc_refugee_remain` int(11) DEFAULT '0',
  `massacre` tinyint(1) DEFAULT '0',
  `hero_wound_to_death` tinyint(1) DEFAULT '0',
  `massacre_count` int(11) DEFAULT '0',
  `hero_wound_to_survived_count` int(11) DEFAULT '0',
  `hero_dead_to_wound_count` int(11) DEFAULT '0',
  `hero_wound_to_death_count` int(11) DEFAULT '0',
  `slaughter_carnival_id` bigint(20) DEFAULT '0',
  `hero_dead_towound_users` varchar(2000) DEFAULT '',
  `hero_wound_tosurvived_users` varchar(2000) DEFAULT '',
  `zombie_hospital_users` varchar(8000) DEFAULT '',
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  `legend_tip` tinyint(1) DEFAULT '0',
  `valley_war_id` bigint(20) DEFAULT '0',
  `valley_war_name` varchar(50) DEFAULT NULL,
  `tk_war_id` BIGINT(20) NULL DEFAULT '0',
  `tk_war_name` VARCHAR(50) NULL DEFAULT NULL,
  `royal_war_id` BIGINT(20) NULL,
  `item_gid` INT(11) NULL,
  `survival_war_id` bigint(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_random_task` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `all_finished` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_recall_undead` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_reinforce_fail` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `target_user_id` int(5) DEFAULT '0',
  `target_custom_icon` int(5) DEFAULT '0',
  `target_system_icon` int(5) DEFAULT '0',
  `target_user_name` varchar(255) DEFAULT '',
  `target_alliance_id` int(5) DEFAULT '0',
  `target_alliance_short_name` varchar(255) DEFAULT '',
  `node_id` int(5) DEFAULT '0',
  `reason` int(5) DEFAULT '0',
  `solider` varchar(100) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_rem_kill_remind` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_replace_chief` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(255) DEFAULT NULL,
  `old_chief_id` bigint(20) NOT NULL DEFAULT '0',
  `new_chief_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_report_bad` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `report_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_return_redpackage` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(255) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `left_mojo` int(11) DEFAULT NULL,
  `left_count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `mail_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `type` tinyint(1) NOT NULL,
  `gid` int(11) NOT NULL,
  `level` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `user_id` (`user_id`),
  KEY `mail_id` (`mail_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_share_link` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_single_chat` (
  `id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `sender_info` varchar(1000) DEFAULT NULL,
  `receiver_info` varchar(1000) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `emoji` INT(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_soldier_to_undead` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_space_war` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `attack_server_id` int(10) NOT NULL DEFAULT '0',
  `defend_server_id` int(10) NOT NULL DEFAULT '0',
  `attack_str` varchar(5000) DEFAULT NULL,
  `defend_str` varchar(5000) DEFAULT NULL,
  `notice_type` int(10) NOT NULL DEFAULT '0',
  `start_time` bigint(20) NOT NULL DEFAULT '0',
  `city_level` int(10) NOT NULL DEFAULT '0',
  `win` tinyint(4) DEFAULT '0',
  `rank` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_spy_active` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `level` int(5) NOT NULL,
  `result` int(5) DEFAULT '1',
  `t_id` bigint(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `node_gid` int(11) DEFAULT '0',
  `node_lvl` int(11) DEFAULT '0',
  `total_res` varchar(1000) DEFAULT NULL,
  `uncharge_res` varchar(1000) DEFAULT NULL,
  `w_max` int(5) NOT NULL,
  `w_cur` int(5) NOT NULL,
  `puppet` varchar(1200) DEFAULT '',
  `academy_tech` varchar(3000) DEFAULT '',
  `user_tech` varchar(3000) DEFAULT '',
  `zombie_tech` text,
  `user_equip` varchar(100) DEFAULT '',
  `reinforce_user` text,
  `solider` varchar(1200) DEFAULT NULL,
  `pet` varchar(2000) NOT NULL DEFAULT '',
  `pet_skills` varchar(2000) NOT NULL DEFAULT '',
  `pet_name` varchar(2000) DEFAULT '',
  `target_info` varchar(2000) DEFAULT '',
  `badge_buffs` varchar(1200) DEFAULT '',
  `nodex` int(10) DEFAULT '-1',
  `nodey` int(10) DEFAULT '-1',
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  `server_id` INT(11) DEFAULT 0 NOT NULL,
  `magics` varchar(200) DEFAULT '',
  `heros` text,
  `equips` text,
  `defence_tower_tech` varchar(100) DEFAULT '',
  `user_all_tech` text,
  `titans` text,
  `fighters` text NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_spy_passive` (
  `id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `attk_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `attacker_x` int(11) DEFAULT '0',
  `attacker_y` int(11) DEFAULT '0',
  `atk_spy_lvl` int(11) DEFAULT '0',
  `spy_node` int(10) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT '0',
  `attacker_info` varchar(2000) DEFAULT '',
  `nodex` int(10) DEFAULT '-1',
  `nodey` int(10) DEFAULT '-1',
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_sys` (
  `id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(4000) DEFAULT NULL,
  `version` varchar(50) DEFAULT '0',
  `url` longtext,
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `send_time` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `photo_banner` varchar(500) DEFAULT '',
  `photo_content` varchar(500) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_system_sync` (
  `id` bigint(20) NOT NULL,
  `sync_time` int(11) DEFAULT NULL,
  `max_sys_mail_id` bigint(20) DEFAULT '0',
  `broadcast_sync_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` text,
  `zh_TW` text,
  `en_US` text,
  `type` int(11) DEFAULT '1',
  `default_lan` int(11) DEFAULT '1',
  `zh_HK` text,
  `jp_JP` text,
  `ko_KR` text,
  `de` text,
  `ar` text,
  `nl` text,
  `fr` text,
  `es` text,
  `pt` text,
  `ru` text,
  `indo` text,
  `th` text,
  `VN` text,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_transport` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `t_user_id` bigint(20) DEFAULT NULL,
  `t_user_name` char(255) DEFAULT NULL,
  `t_user_sys_icon` bigint(20) DEFAULT NULL,
  `t_user_cus_icon` bigint(20) DEFAULT NULL,
  `t_alliance_id` bigint(20) DEFAULT NULL,
  `t_alliance_short_name` char(255) DEFAULT NULL,
  `t_alliance_full_name` char(255) DEFAULT NULL,
  `t_alliance_flag` char(255) DEFAULT NULL,
  `goods` char(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_treasure` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `cate` int(11) DEFAULT '0',
  `summon_user` bigint(20) NOT NULL DEFAULT '0',
  `x` int(11) DEFAULT '0',
  `y` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `res` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_upload_alliance_flag` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT '0',
  `chief_id` bigint(20) DEFAULT '0',
  `chief_name` varchar(255) DEFAULT '',
  `flag` varchar(255) DEFAULT '',
  `status` int(11) NOT NULL DEFAULT '2',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_user_bind_channel` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_user_icon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `status` int(5) DEFAULT '0',
  `punish_time` int(10) DEFAULT '0',
  `send_time` int(10) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

CREATE TABLE `mail_user_protect` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_visit_fb` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_visit_npc` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `visitor` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `res` varchar(255) DEFAULT '',
  `level` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_water_monster` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_welcome` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `text_id` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_worship_alliance_flag` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `alliance_id` bigint(255) DEFAULT NULL,
  `times` int(11) NOT NULL DEFAULT '0',
  `ind` int(11) NOT NULL DEFAULT '0',
  `score` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `material_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mod_chat_mail` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `sender_info` varchar(1000) DEFAULT NULL,
  `receiver_info` varchar(1000) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `is_sender_mod` tinyint(3) unsigned NOT NULL,
  `is_receiver_mod` tinyint(3) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mod_chat_mail_sync` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `sender_info` varchar(1000) DEFAULT NULL,
  `receiver_info` varchar(1000) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `is_sender_mod` tinyint(3) unsigned NOT NULL,
  `is_receiver_mod` tinyint(3) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `month_card` (
  `user_id` bigint(20) NOT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  `last_reward_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `user_id_UNIQUE` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `monthcard_shop` (
  `user_id` bigint(20) NOT NULL,
  `sell` varchar(2000) NOT NULL DEFAULT '',
  `buy` varchar(2000) NOT NULL DEFAULT '',
  `refresh_time` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `npc_6_node` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) unsigned NOT NULL,
  `gid` int(10) unsigned NOT NULL DEFAULT '0',
  `level` int(10) unsigned NOT NULL DEFAULT '0',
  `create_time` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `npc_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` int(11) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `left_count` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `visitors` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `node_id` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `offline_msg` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `notice_id` bigint(20) DEFAULT NULL,
  `t1` varchar(50) DEFAULT NULL,
  `t2` varchar(50) DEFAULT NULL,
  `t3` varchar(50) DEFAULT NULL,
  `t4` varchar(50) DEFAULT NULL,
  `c1` varchar(1000) DEFAULT NULL,
  `c2` varchar(1000) DEFAULT NULL,
  `c3` varchar(50) DEFAULT NULL,
  `c4` varchar(50) DEFAULT NULL,
  `send` tinyint(1) NOT NULL,
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `online_reward` (
  `user_id` bigint(20) NOT NULL,
  `sign_in_days` int(11) DEFAULT NULL,
  `sign_in_reward_time` bigint(20) DEFAULT NULL,
  `last_refresh_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `payment_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `order_id` varchar(45) DEFAULT NULL,
  `payment_channel` varchar(45) DEFAULT NULL,
  `status` tinyint(4) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `source_order_id` varchar(1000) DEFAULT NULL,
  `payment_type` tinyint(4) DEFAULT NULL,
  `source` varchar(45) DEFAULT NULL,
  `ammount` float DEFAULT '0',
  `redeem` tinyint(1) DEFAULT '0',
  `act_name` varchar(100) DEFAULT NULL,
  `display_currency` VARCHAR (200) NULL DEFAULT '',
  `local_currency_type` VARCHAR (200) NULL DEFAULT '',
  `local_currency_amount` float DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `order_id` (`order_id`),
  KEY `gid` (`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `pet` (
  `user_id` bigint(20) NOT NULL,
  `name` varchar(200) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `advance_level` int(11) DEFAULT '0',
  `status` int(11) DEFAULT '0',
  `xp` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `stamina` int(11) DEFAULT '0',
  `last_update_stamina_time` int(11) DEFAULT '0',
  `troop_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `id_UNIQUE` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `pet_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `slot` int(11) DEFAULT '0',
  `used` tinyint(4) DEFAULT '0',
  `xp` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `gid` (`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `pns_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `notice_id` int(10) DEFAULT NULL,
  `t1` varchar(50) DEFAULT NULL,
  `t2` varchar(50) DEFAULT NULL,
  `t3` varchar(50) DEFAULT NULL,
  `t4` varchar(50) DEFAULT NULL,
  `c1` varchar(50) DEFAULT NULL,
  `c2` varchar(50) DEFAULT NULL,
  `c3` varchar(50) DEFAULT NULL,
  `c4` varchar(50) DEFAULT NULL,
  `send` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `pve_chapter_node_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `user_id` bigint(20) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `last_attack_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`) USING BTREE,
  UNIQUE KEY `nodeid` (`node_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `rank_board` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT '0',
  `user_id` bigint(20) NOT NULL,
  `score` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `red_package` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `message` varchar(500) DEFAULT NULL,
  `chat_id` bigint(20) DEFAULT NULL,
  `data` varchar(5000) DEFAULT NULL,
  `invalid` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `finish_time` (`finish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `remove_building_ids` (
  `id` bigint(20) unsigned NOT NULL DEFAULT '0'
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `report_ban` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `report_id` bigint(20) DEFAULT '0',
  `report_type` int(11) DEFAULT '0',
  `ban_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `report_id_normal` (`report_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `report_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `report_id` bigint(20) DEFAULT '0',
  `report_type` int(11) DEFAULT '0',
  `reported_user_id` bigint(20) DEFAULT '0',
  `report_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `res_buyer` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `attack_time` int(11) DEFAULT NULL,
  `target_user_id` bigint(20) DEFAULT NULL,
  `node_id` int(11) DEFAULT NULL,
  `food` int(11) DEFAULT NULL,
  `oil` int(11) DEFAULT NULL,
  `rare_earth` int(11) DEFAULT NULL,
  `iron` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `target_user_id` (`target_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `res_seller` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `teleport_time` int(11) DEFAULT NULL,
  `attacked_time` int(11) DEFAULT NULL,
  `ip` varchar(45) DEFAULT NULL,
  `attacked_count` int(11) DEFAULT NULL,
  `food` int(11) DEFAULT NULL,
  `oil` int(11) DEFAULT NULL,
  `rare_earth` int(11) DEFAULT NULL,
  `iron` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `resource_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) DEFAULT '0',
  `farmed_resource` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `refresh_time` bigint(20) DEFAULT '0',
  `recover_time` bigint(20) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`) USING BTREE,
  UNIQUE KEY `nodeid` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `script_cheater` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `time` bigint(20) DEFAULT NULL,
  `count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `server_conf` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(200) NOT NULL,
  `version` varchar(45) NOT NULL,
  `source_dir` varchar(100) NOT NULL,
  `target_dir` varchar(100) NOT NULL,
  `server_url` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_war_reward_flag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `rewards` varchar(2000) DEFAULT NULL,
  `rank` int(10) DEFAULT '0',
  `notice` int(10) DEFAULT '0',
  `send` tinyint(4) DEFAULT '0',
  `win` tinyint(4) DEFAULT '0',
  `attack_server_id` int(10) DEFAULT '0',
  `defend_server_id` int(10) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `send` (`send`)
) ENGINE=InnoDB AUTO_INCREMENT=1000 DEFAULT CHARSET=utf8;

CREATE TABLE `space_war_user_flag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` int(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `summon_monster_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT '0',
  `hp` double NOT NULL DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `summon_user` bigint(20) NOT NULL DEFAULT '0',
  `summon_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `nodeid` (`node_id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `system_ban_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `ban_type` int(10) DEFAULT NULL,
  `ban_device` varchar(100) DEFAULT NULL,
  `end_time` int(11) DEFAULT NULL,
  `ban_chat` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `system_conf` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `server_id` int(11) DEFAULT NULL,
  `name` varchar(100) DEFAULT NULL,
  `long_value1` bigint(20) DEFAULT NULL,
  `int_value1` int(11) DEFAULT NULL,
  `string_value1` varchar(1000) DEFAULT NULL,
  `text_value1` text,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name_UNIQUE` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

insert into system_conf (name, string_value1) value('baidu_trans_url','http://fanyi.baidu.com/v2transapi?from=auto');
insert into system_conf (name, string_value1) value('gg_trans_url','http://translate.google.com/translate_a/single?client=gtx&sl=auto&dt=t');
insert into system_conf (name, int_value1) value('opening_cg','1');

CREATE TABLE `talkingdata` (
  `user_id` bigint(20) NOT NULL,
  `tdid` varchar(300) DEFAULT NULL,
  `campaign` varchar(45) DEFAULT NULL,
  `media_source` varchar(45) DEFAULT NULL,
  `timestamp` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `tech_academy` (
  `user_id` bigint(20) unsigned NOT NULL,
  `techs` varchar(3000) NOT NULL,
  `magics` varchar(200) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `ticker_notification` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` int(11) NOT NULL,
  `target_id` int(11) NOT NULL,
  `count` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `target_id` (`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `topic_comment_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` text,
  `zh_TW` text,
  `en_US` text,
  `user_id` bigint(20) DEFAULT NULL,
  `at_user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `topic_id` bigint(20) DEFAULT '0',
  `gif` int(11) DEFAULT '0',
  `emoji` INT(11) NULL DEFAULT 0,
  `zh_HK` text,
  `jp_JP` text,
  `ko_KR` text,
  `default_lan` tinyint(4) DEFAULT '0',
  `de` text,
  `ar` text,
  `nl` text,
  `fr` text,
  `es` text,
  `pt` text,
  `ru` text,
  `indo` text,
  `th` text,
  `VN` text,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `topic_content_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` text,
  `zh_TW` text,
  `en_US` text,
  `zh_HK` text,
  `jp_JP` text,
  `ko_KR` text,
  `default_lan` tinyint(4) DEFAULT '0',
  `de` text,
  `ar` text,
  `nl` text,
  `fr` text,
  `es` text,
  `pt` text,
  `ru` text,
  `indo` text,
  `th` text,
  `VN` text,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `topic_follow` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `topic_id` bigint(20) DEFAULT '0',
  `follow_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `topic_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `send_time` int(11) DEFAULT '0',
  `likes` text,
  `unlikes` varchar(600) DEFAULT NULL,
  `gifts` varchar(50) DEFAULT NULL,
  `comments` text,
  `title_id` int(11) DEFAULT '0',
  `text_id` int(11) DEFAULT '0',
  `share` tinyint(1) DEFAULT '0',
  `last_comment_time` int(11) DEFAULT '0',
  `only_sender` tinyint(1) DEFAULT '0',
  `battle_report` bigint(20) NOT NULL DEFAULT '0',
  `draw_id` bigint(20) NOT NULL DEFAULT '0',
  `alli_battle_report` bigint(20) NOT NULL DEFAULT '0',
  `alli_battle_report_info` varchar(5000) DEFAULT NULL,
  `ticker` tinyint(1) DEFAULT '0',
  `equip_gid` int(11) DEFAULT '0',
  `equip_level` int(11) DEFAULT '0',
  `equip_excellent_gid` int(11) DEFAULT '0',
  `equip_excellent_value` int(11) DEFAULT '0',
  `equip_strength_lvl` int(11) DEFAULT '0',
  `hero_gid` int(11) DEFAULT '0',
  `hero_star` int(11) DEFAULT '0',
  `city_war_point` int(11) DEFAULT '-1',
  `president_package_id` int(11) DEFAULT '0',
  `titan` varchar(3000) DEFAULT '',
  `team` VARCHAR(2000) NULL DEFAULT '' COMMENT '队伍信息',
  `share_hero` varchar(2000) DEFAULT '',
  `v1` VARCHAR(3000) DEFAULT '',
  `diamonds` varchar(30) NOT NULL DEFAULT '',
  `assessed_power` int default 0 comment '战力评价分享，综合评分',
  `part_power` varchar(500) default '' comment '战力评价分享，各部分评分',
  `building_power` varchar(500) default '' comment '战力评价分享，建筑细分评分',
  `equip_power` varchar(500) default '' comment '战力评价分享，装备细分评分',
  `titan_power` varchar(500) default '' comment '战力评价分享，泰坦细分评分',
  `zombie_power` varchar(500) default '' comment '战力评价分享，生化细分评分',
  `hero_power` varchar(500) default '' comment '战力评价分享，副官细分评分',
  `fighter_power` varchar(500) DEFAULT '' NULL COMMENT '战力评价分享，战机细分评分',
  `emoji` INT(11) NULL DEFAULT 0,
  `bighit` VARCHAR(100) NULL,
  `deco_building` VARCHAR(1000) COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '海岛装饰',
  `deco_dock` VARCHAR(1000) COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '海岛码头',
  `fighter` text NULL COMMENT '飞行单位',
  `give_flower` varchar(500) NULL DEFAULT '',
  `type` int(11) DEFAULT '0' COMMENT '话题类型',
  `sur_share_id` bigint(20) DEFAULT '-1',
  `unrivaled_monthly_score` int(11) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `topic_title_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` text,
  `zh_TW` text,
  `en_US` text,
  `zh_HK` text,
  `jp_JP` text,
  `ko_KR` text,
  `default_lan` tinyint(4) DEFAULT '0',
  `de` text,
  `ar` text,
  `nl` text,
  `fr` text,
  `es` text,
  `pt` text,
  `ru` text,
  `indo` text,
  `th` text,
  `VN` text,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `transfer_log` (
  `user_id` bigint(20) DEFAULT NULL,
  `time` int(11) DEFAULT NULL,
  `type` int(11) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `transfer_resource_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `date` varchar(10) DEFAULT NULL,
  `method` varchar(40) DEFAULT NULL,
  `from_user_id` bigint(20) DEFAULT NULL,
  `food` int(11) DEFAULT NULL,
  `oil` int(11) DEFAULT NULL,
  `iron` int(11) DEFAULT NULL,
  `rare_earth` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `from_user_id` (`from_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `treasure_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `summon_user` bigint(20) DEFAULT '0',
  `summon_time` int(10) DEFAULT '0',
  `farmed_resource` int(11) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `expire_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `nodeid` (`node_id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `treasure_node_extra` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `refresh_time` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `count` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `troop_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `target_user_id` bigint(20) DEFAULT '0',
  `from_node` bigint(20) DEFAULT '0',
  `to_node` bigint(20) DEFAULT '0',
  `march_type` tinyint(4) DEFAULT '0',
  `march_status` tinyint(4) DEFAULT '0',
  `resource` varchar(200) DEFAULT NULL,
  `start_march_time` bigint(20) DEFAULT NULL,
  `end_march_time` bigint(20) DEFAULT '0',
  `soldiers` varchar(2000) DEFAULT NULL,
  `fighter_id` bigint(20) DEFAULT 0 NULL,
  `end_farm_time` bigint(20) DEFAULT '0',
  `source_type` tinyint(4) DEFAULT '0',
  `farm_speed` float DEFAULT '0',
  `res_load` int(11) DEFAULT '0',
  `refresh_farm_time` bigint(20) DEFAULT '0',
  `start_rally_time` bigint(20) DEFAULT '0',
  `battle_pos` tinyint(4) DEFAULT '0',
  `rally_leader` bigint(20) DEFAULT NULL,
  `rally_partners` varchar(2000) DEFAULT NULL,
  `position` float DEFAULT '0',
  `march_time` int(11) DEFAULT '0',
  `used_stamina` int(11) DEFAULT '0',
  `temp_used_stamina` int(11) DEFAULT '0',
  `rally_node` bigint(20) DEFAULT NULL,
  `alliance_boss_id` bigint(20) NOT NULL DEFAULT '0',
  `end_battle_time` bigint(20) DEFAULT '0',
  `rem_kill_gid` int(11) DEFAULT '0',
  `rem_kill_level` int(11) DEFAULT NULL,
  `pet_stamina` int(11) DEFAULT '0',
  `rally_leader_user` bigint(20) DEFAULT '0',
  `server_id` int(20) DEFAULT '0',
  `path_nodes` varchar(5000) DEFAULT NULL,
  `node_size` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '1',
  `black_land` int(11) DEFAULT '1',
  `safe_remove_server_id` int(11) DEFAULT NULL,
  `automatic_kill_monster_index` int(11) DEFAULT NULL,
  `cross_carnival_id` bigint(20) DEFAULT '0' COMMENT '跨服激战活动id',
  `used_uranium_monster_item` int(11) default 0,
  `transport_succ` TINYINT(4) DEFAULT 0 NULL,
  `pre_soldier_power` BIGINT(20) NULL DEFAULT 0 COMMENT '战斗前部队的总战力',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `tutorial_info` (
  `user_id` bigint(20) NOT NULL,
  `step` varchar(1000) DEFAULT NULL,
  `finish` tinyint(1) NOT NULL DEFAULT '0',
  `show_ids` varchar(1024) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `tutorial_task_info` (
  `user_id` bigint(20) NOT NULL,
  `tasks` text DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `tutorial_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `step` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_accumulate_consume_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `total_mojo` int(10) unsigned NOT NULL,
  `mojo_reward` varchar(1000) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_accumulate_payment_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `total_mojo` int(10) unsigned NOT NULL,
  `mojo_reward` varchar(1000) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `u_act` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_achieve` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `cate` int(11) DEFAULT '0',
  `rank` int(11) DEFAULT '0',
  `t1` bigint(20) DEFAULT '0',
  `cc1` bigint(20) DEFAULT '0',
  `tc1` bigint(20) DEFAULT '0',
  `t2` bigint(20) DEFAULT '0',
  `cc2` bigint(20) DEFAULT '0',
  `tc2` bigint(20) DEFAULT '0',
  `t3` bigint(20) DEFAULT '0',
  `cc3` bigint(20) DEFAULT '0',
  `tc3` bigint(20) DEFAULT '0',
  `t4` bigint(20) DEFAULT '0',
  `cc4` bigint(20) DEFAULT '0',
  `tc4` bigint(20) DEFAULT '0',
  `t5` bigint(20) DEFAULT '0',
  `cc5` bigint(20) DEFAULT '0',
  `tc5` bigint(20) DEFAULT '0',
  `c1` bigint(20) DEFAULT '0',
  `c2` bigint(20) DEFAULT '0',
  `c3` bigint(20) DEFAULT '0',
  `c4` bigint(20) DEFAULT '0',
  `c5` bigint(20) DEFAULT '0',
  `r1` tinyint(1) DEFAULT '0',
  `r2` tinyint(1) DEFAULT '0',
  `r3` tinyint(1) DEFAULT '0',
  `r4` tinyint(1) DEFAULT '0',
  `r5` tinyint(1) DEFAULT '0',
  `display` tinyint(1) DEFAULT '0',
  `wear` tinyint(1) DEFAULT '0',
  `survival_war_ext` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_act_mons_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `today_times` int(11) DEFAULT '0',
  `last_attack_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT '0',
  `data` varchar(400) DEFAULT NULL,
  `finish` tinyint(1) DEFAULT '0',
  `activity_type` int(11) DEFAULT NULL,
  `value1` int(11) DEFAULT NULL,
  `value2` int(11) DEFAULT NULL,
  `value3` int(11) DEFAULT NULL,
  `value4` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_alliance_boss` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `global_state_id` bigint(20) unsigned NOT NULL COMMENT '全局的id，表示哪一周',
  `score` int(10) unsigned NOT NULL COMMENT '积分',
  `fight_count` int(10) unsigned NOT NULL,
  `kill_count` int(10) unsigned NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) unsigned DEFAULT '0' COMMENT '参加丧尸暴动所在的联盟',
  `last_refresh_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `global_state` (`global_state_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_army` (
  `user_id` bigint(20) unsigned NOT NULL,
  `soldier_map` varchar(1200) DEFAULT '[]',
  `wounded_map` varchar(1200) DEFAULT '[]',
  `zombie_hospital_reset` INT NULL DEFAULT 0,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_badge_buff` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_badge_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_battle_stat` (
  `user_id` bigint(20) unsigned NOT NULL,
  `win_count` int(10) unsigned NOT NULL,
  `lose_count` int(10) unsigned NOT NULL,
  `attack_win` int(10) unsigned NOT NULL,
  `attack_lose` int(10) unsigned NOT NULL,
  `defence_win` int(10) unsigned NOT NULL,
  `detect_count` int(10) unsigned NOT NULL,
  `kill_count` bigint(20) unsigned NOT NULL default '0',
  `death_count` int(10) unsigned NOT NULL,
  `cure_count` int(10) unsigned NOT NULL,
  `defence_lose` int(10) DEFAULT '0',
  `gather_res` int(10) DEFAULT '0',
  `transport_res` int(10) DEFAULT '0',
  `start_march` int(10) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_bind_idcard` (
  `id` bigint(20) NOT NULL,
  `bind` int(11) DEFAULT NULL,
  `online_time` int(11) DEFAULT NULL,
  `last_login_time` int(11) DEFAULT NULL,
  `notify_count` int(11) DEFAULT NULL,
  `card_number` varchar(45) DEFAULT NULL,
  `name` varchar(45) DEFAULT NULL,
  `bind_time` int(11) DEFAULT NULL,
  `bind_count` int(11) DEFAULT NULL,
  `is_check` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `c_h` (`is_check`),
  KEY `c_n` (`card_number`),
  KEY `bd` (`bind`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_bind_phone` (
  `user_id` bigint(20) unsigned NOT NULL,
  `phone` varchar(45) DEFAULT '',
  `bind_device_id` varchar(45) DEFAULT '',
  `verified_device_id` varchar(45) DEFAULT '',
  `verification_code` varchar(45) DEFAULT '',
  `last_send_code_time` bigint(20) unsigned NOT NULL,
  `bind_phones` varchar(1000) DEFAULT '',
  `total_send_count` int(10) unsigned NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_building` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `gid` int(10) unsigned NOT NULL,
  `level` tinyint(3) unsigned NOT NULL,
  `status` tinyint(3) unsigned NOT NULL,
  `finish_time` int(10) unsigned NOT NULL DEFAULT '0',
  `produce_time` int(10) unsigned NOT NULL DEFAULT '0',
  `prods` varchar(2000) NOT NULL DEFAULT '',
  `build_position` tinyint(3) unsigned NOT NULL,
  `can_help` tinyint(4) DEFAULT '0',
  `build_queue` int(5) NOT NULL DEFAULT '0',
  `unharvests` varchar(1000) DEFAULT '',
  `history_flag` int(11) DEFAULT '0',
  `history_cost` varchar(1000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100000 DEFAULT CHARSET=utf8;

CREATE TABLE `user_captcha` (
  `id` bigint(20) NOT NULL,
  `captcha` varchar(45) DEFAULT NULL,
  `captcha_last_day` int(11) DEFAULT '0',
  `last_captcha_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_consume_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `bought_count` int(11) DEFAULT NULL,
  `chest` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_daily_task` (
  `user_id` bigint(20) NOT NULL,
  `refresh_time` bigint(20) DEFAULT '0',
  `index_list` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_daily_task_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `ind` int(11) DEFAULT '0',
  `target_count` int(11) DEFAULT '0',
  `finish_times` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `refresh_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `timestamp` bigint(20) DEFAULT NULL,
  `data` longtext,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `user_donate` (
  `user_id` bigint(20) NOT NULL,
  `cding` tinyint(4) DEFAULT NULL,
  `cd_time` int(11) DEFAULT NULL,
  `score` int(11) DEFAULT NULL,
  `cd_time2` int(11) DEFAULT NULL,
  `cding2` int(11) DEFAULT NULL,
  `res_times` int(11) DEFAULT '15',
  `res_refresh_time` int(11) DEFAULT '0',
  `mojo_times` int(11) DEFAULT '15',
  `mojo_refresh_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_donate_log` (
  `user_id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `history_donate` int(11) DEFAULT '0',
  `week_donate` int(11) DEFAULT '0',
  `week_donate_time` bigint(20) DEFAULT '0',
  `daily_donate` int(11) DEFAULT '0',
  `daily_donate_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `alliance_id_normal` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_draw_info` (
  `user_id` bigint(20) NOT NULL,
  `last_refresh_time` bigint(20) DEFAULT '0',
  `lucky` varchar(2000) DEFAULT '',
  `lucky_take` varchar(2000) DEFAULT '',
  `divine` varchar(2000) DEFAULT '',
  `divine_take` varchar(2000) DEFAULT '',
  `draw_type` int(10) DEFAULT '0',
  `divine_reset` int(10) DEFAULT '0',
  `lucky_reset` int(10) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_exchange_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `count` varchar(300) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `u_act` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_hotsale` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `gid` int(11) NOT NULL,
  `level` int(11) NOT NULL,
  `count` int(11) NOT NULL DEFAULT '0',
  `bought_count` int(11) DEFAULT '0',
  `item_id` int(10) DEFAULT '0',
  `special` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_icon` (
  `user_id` bigint(20) NOT NULL,
  `sys_icon` bigint(20) DEFAULT NULL,
  `cus_icon` bigint(20) DEFAULT NULL,
  `approve_icon` bigint(20) NOT NULL DEFAULT '0',
  `upload_time` int(11) DEFAULT NULL,
  `punish_time` int(11) DEFAULT NULL,
  `next_upload_time` int(11) DEFAULT '0',
  `need_approve` tinyint(5) NOT NULL DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `tips` varchar(2000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_idfa` (
  `user_id` bigint(20) NOT NULL,
  `idfa` varchar(100) DEFAULT NULL,
  `source` varchar(100) DEFAULT NULL,
  `google_id` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_info` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  `food` int(10) DEFAULT '0',
  `oil` int(10) DEFAULT '0',
  `iron` int(10) DEFAULT '0',
  `rareEarth` int(10) DEFAULT '0',
  `food2` int(10) DEFAULT '0',
  `oil2` int(10) DEFAULT '0',
  `iron2` int(10) DEFAULT '0',
  `rareEarth2` int(10) DEFAULT '0',
  `soul_coin` int(10) DEFAULT '0',
  `free_mojo` int(10) DEFAULT '0',
  `mojo` int(10) DEFAULT '0',
  `level` int(10) DEFAULT '0',
  `power` int(10) DEFAULT '0',
  `create_time` int(10) DEFAULT '0',
  `xp` int(10) DEFAULT '0',
  `token` varchar(200) DEFAULT NULL,
  `city_node` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `last_refresh_upkeep_time` int(10) DEFAULT '0',
  `vip_lv` int(10) DEFAULT '0',
  `icon` int(10) DEFAULT NULL,
  `high_energe_ore` int(10) DEFAULT '0',
  `honor_title` varchar(45) DEFAULT NULL,
  `language` int(11) DEFAULT NULL,
  `last_sync_time` int(11) DEFAULT NULL,
  `totem_frag` int(10) unsigned zerofill DEFAULT '0000000000',
  `monster_level` int(11) DEFAULT '0',
  `stamina` int(10) NOT NULL,
  `last_update_stamina_time` int(11) DEFAULT NULL,
  `last_login_reward_time` int(11) DEFAULT '0',
  `register_channel` varchar(45) DEFAULT NULL,
  `login_channel` varchar(45) DEFAULT NULL,
  `ch_uid` varchar(100) DEFAULT NULL,
  `never_join_alliance` tinyint(1) NOT NULL DEFAULT '1',
  `finish_alliance_move_city` int(10) DEFAULT '0',
  `country_code` varchar(10) DEFAULT NULL,
  `register_ip_country` varchar(10) DEFAULT NULL,
  `ip_country` varchar(10) DEFAULT NULL,
  `novice_protect` tinyint(1) DEFAULT '0',
  `bind_channel` varchar(45) DEFAULT NULL,
  `server_id` int(11) DEFAULT '0',
  `device_id` varchar(100) DEFAULT NULL,
  `device_model` varchar(100) DEFAULT NULL,
  `refer_source` varchar(100) DEFAULT NULL,
  `client_version` varchar(80) DEFAULT NULL,
  `beck` int(10) DEFAULT '0',
  `mod_user` int(10) unsigned DEFAULT '0',
  `luck_coin` int(10) NOT NULL DEFAULT '0',
  `crystal_coin` int(10) NOT NULL DEFAULT '0',
  `source_channel` varchar(80) DEFAULT '',
  `military_xp` int(10) DEFAULT '0',
  `military_level` int(10) DEFAULT '0',
  `guardian_xp` int(10) NOT NULL DEFAULT '0',
  `guardian_xp_convert` int(10) NOT NULL DEFAULT '0',
  `guardian_xp_time` int(10) NOT NULL DEFAULT '0',
  `prayer_card` int(11) DEFAULT '0',
  `jumped_crosswar` int(10) DEFAULT '0',
  `jumped_server_id` int(10) DEFAULT '0',
  `jumped_city_node` bigint(20) DEFAULT '0',
  `agree_gdpr` tinyint(4) DEFAULT '0',
  `open_function_step` int(10) NOT NULL DEFAULT '0',
  `world_stage_reward` int(10) NOT NULL DEFAULT '1',
  `zcoin` int(11) NOT NULL DEFAULT '0',
  `pcoin` int(11) NOT NULL DEFAULT '0',
  `endless_coin` int(11) DEFAULT '0',
  `magic_crystal` int(11) DEFAULT '0',
  `merge_from_server` int(11) DEFAULT '0',
  `pi` varchar(38) DEFAULT '',
  `flame` INT(11) NULL DEFAULT 0,
  `free_flame` INT(11) NULL DEFAULT 0,
  `gm_flame` INT(11) NULL DEFAULT 0,
  `gmtag` INT(11) DEFAULT 0,
  `destroy_ios_state` INT(10) NULL DEFAULT 0,
  `destroy_ios_time` INT(10) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name_UNIQUE` (`name`),
  KEY `jump_server_id` (`jumped_server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_info_ext` (
  `id` bigint(20) NOT NULL,
  `signature` varchar(2000) NOT NULL,
  `open_all_language` tinyint(1) DEFAULT '0',
  `os_version` varchar(100) DEFAULT NULL,
  `review_pop_type` int(10) DEFAULT '0',
  `review_pop_time` bigint(20) DEFAULT '0',
  `feedback_update_time` int(11) DEFAULT '0',
  `appflyer_id` varchar(100) DEFAULT NULL,
  `welfare_time` int(11) DEFAULT '0',
  `ip` varchar(45) DEFAULT NULL,
  `has_send_bind_reward` tinyint(3) unsigned DEFAULT '0',
  `current_device_id` varchar(100) DEFAULT NULL,
  `ban` tinyint(4) DEFAULT '0',
  `send_alli_raid_start_mail` tinyint(4) DEFAULT '0',
  `send_alli_battle_start_mail` tinyint(4) DEFAULT '0',
  `battle_field_sync_type` int(10) DEFAULT '1000',
  `battle_field_war_id` bigint(20) DEFAULT '0',
  `ios_jb` int(10) DEFAULT '0',
  `task_score_reward` tinyint(4) DEFAULT '0',
  `task_city_reward` tinyint(4) DEFAULT '0',
  `task_flag_reward` tinyint(4) DEFAULT '0',
  `min_tower_power` bigint(20) DEFAULT '0',
  `sub_channel` varchar(2000) DEFAULT '',
  `alli_mission_refresh_time` int(11) NOT NULL DEFAULT '0',
  `share_link_time` int(11) DEFAULT '0',
  `send_badge_start_mail` tinyint(1) DEFAULT '0',
  `open_pve` tinyint(1) DEFAULT '0',
  `pve_chapters` varchar(2000) DEFAULT '',
  `pve_tip` tinyint(1) DEFAULT '0',
  `min_alli_tower_power` bigint(20) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_war_x` int(10) DEFAULT '0',
  `legend_war_y` int(10) DEFAULT '0',
  `expedition_war_id` bigint(20) DEFAULT '0' COMMENT '远征warid',
  `expedition_war_x` int(10) DEFAULT '0' COMMENT '远征坐标x',
  `expedition_war_y` int(10) DEFAULT '0' COMMENT '远征坐标y',
  `init_expedition_war` tinyint(1) DEFAULT '0' COMMENT '第一次开启远征是否发送过邮件',
  `client_err` tinyint(1) DEFAULT '0',
  `last_world_stage` int(11) DEFAULT '0',
  `anonymous_send_gift` int(11) NOT NULL DEFAULT '0',
  `ban_sim` int(11) DEFAULT '0',
  `ban_computer` int(11) DEFAULT '0',
  `licu1` int(11) DEFAULT '0',
  `ali_stage_task_finished` varchar(2000) DEFAULT '',
  `ali_stage_task_can_reward` varchar(2000) DEFAULT '',
  `last_package_pop_time` bigint(20) DEFAULT '0',
  `sync_afinfo` tinyint(4) DEFAULT '0',
  `sso_user_id` bigint(20) NOT NULL DEFAULT '0',
  `sso_server_id` int(11) NOT NULL DEFAULT '0',
  `send_equip_diamond_open` int(11) NOT NULL DEFAULT '0',
  `client_touch` int(10) DEFAULT '-1',
  `client_power` int(10) DEFAULT '-1',
  `payment_sum` float DEFAULT NULL,
  `skin_remind` tinyint(4) DEFAULT '0',
  `reward_bind_channels` varchar(1000) DEFAULT NULL,
  `anti_indulged` int(11) DEFAULT '0',
  `gold_buy_titan_stamina_time` bigint(20) DEFAULT '0' COMMENT '黄金购买泰坦体力次数',
  `titan_skin_popup_rewarded` int(11) DEFAULT '0' COMMENT '泰坦皮肤弹窗是否已经领奖',
  `titan_skin_queen_popup` tinyint(4) DEFAULT '0' COMMENT '赛车活动的泰坦女王皮肤弹窗',
  `minimap_guide` tinyint(4) NOT NULL DEFAULT '0' COMMENT '小地图触发引导',
  `uraniumcard_popup` tinyint(4) NOT NULL DEFAULT '0',
  `badge_guide` tinyint(4) NOT NULL DEFAULT '0',
  `create_group_chat_time` varchar(200) DEFAULT '',
  `tutorial_index` int(11) NOT NULL DEFAULT '0',
  `init_deco` tinyint(4) DEFAULT '0',
  `deco_guide` int(11) DEFAULT '0',
  `user_name_cd` int(11) DEFAULT '0' COMMENT '重置玩家名CD',
  `hero_self_select_super_attri_guide` int(11) DEFAULT '0' COMMENT '副官超凡属性自选引导',
  `open_server_auth_channels` varchar(200) DEFAULT '',
  `attacker_power_limit` int(11) DEFAULT '0' COMMENT '防战力低于此数值的玩家骚扰',
  `royal_war_id` bigint(20) DEFAULT '0',
  `royal_battle_field` int(11) DEFAULT '0',
  `royal_war_x` int(11) DEFAULT '0',
  `royal_war_y` int(11) DEFAULT '0',
  `join_royal_war` tinyint(4) DEFAULT '0',
  `client_memory` bigint(20) DEFAULT NULL,
  `signature_change_time` bigint(20) DEFAULT '0',
  `survival_war_id` bigint(20) DEFAULT '0',
  `survival_alli_node_id` bigint(20) DEFAULT '0',
  `unrivaled_monthly_activity_guide` int(11) DEFAULT 0,
  `web_welfare_center_unique_reward_time` bigint(20) DEFAULT '0',
  `web_welfare_center_daily_reward_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_invite` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `invitee` bigint(20) DEFAULT NULL,
  `city_level` int(11) DEFAULT NULL,
  `level_rewards` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `user_invite_info` (
  `user_id` bigint(20) NOT NULL,
  `invitor` bigint(20) DEFAULT NULL,
  `invitee_rewards` varchar(500) DEFAULT NULL,
  `get_level_reward` tinyint(3) unsigned DEFAULT '0',
  `invite_shorter_url` varchar(200) DEFAULT '',
  `create_shorter_url_time` bigint(20) unsigned DEFAULT '0',
  `is_pop_trans_server` tinyint(3) unsigned DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `user_laba_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `reward_id` int(11) DEFAULT '0',
  `reward_count` int(11) DEFAULT '0',
  `rate` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `total_count` int(11) DEFAULT '0',
  `day_count` int(11) DEFAULT '0',
  `last_reward` varchar(500) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`),
  KEY `act_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_land` (
  `user_id` bigint(20) NOT NULL,
  `lands` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_login_reward_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `u_act` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_loop_mojo_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `current` int(11) DEFAULT '0',
  `total` int(11) DEFAULT '0',
  `times` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_market_data` (
  `user_id` bigint(20) NOT NULL,
  `create_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `move_city` tinyint(4) DEFAULT '0',
  `tutorial10` tinyint(4) DEFAULT '0',
  `nickname` tinyint(4) DEFAULT '0',
  `alliance` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_npc6_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `today_times` int(11) DEFAULT '0',
  `last_attack_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_custom_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `pack` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',
  `cur` int(11) DEFAULT '0',
  `max` int(11) DEFAULT '0',
  `total` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_fund_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `levels` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_server_activity_flag` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_server_activity_star` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `target` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_wish_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `pay` int(11) DEFAULT '0',
  `win` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_package_payment_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `send_list` varchar(300) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `u_act` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_payment_pkg_accumulate_power` (
  `user_id` bigint(20) NOT NULL,
  `city_level` int(11) DEFAULT '0',
  `accumulate_power_lose` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_payment_point` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT '0',
  `ind` int(11) DEFAULT '0',
  `castle_level` int(11) DEFAULT NULL,
  `building_gid` int(11) DEFAULT NULL,
  `building_level` int(11) DEFAULT NULL,
  `time` int(11) DEFAULT NULL,
  `buy_time` int(11) DEFAULT NULL,
  `status` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `gid` (`gid`),
  KEY `ind` (`ind`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_point` (
  `id` bigint(20) NOT NULL,
  `intro` int(10) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_power_stat` (
  `user_id` bigint(20) unsigned NOT NULL,
  `troop` int(10) unsigned NOT NULL DEFAULT '0',
  `building` int(10) unsigned NOT NULL DEFAULT '0',
  `academy_tech` int(10) unsigned NOT NULL DEFAULT '0',
  `defence` int(10) unsigned NOT NULL DEFAULT '0',
  `equip` int(10) NOT NULL DEFAULT '0',
  `pure` int(10) NOT NULL DEFAULT '0',
  `pet` int(11) DEFAULT '0',
  `badge` int(11) DEFAULT '0',
  `hero` int(11) DEFAULT '0',
  `zombie_gene` int(11) NULL DEFAULT 0 COMMENT '生化基因带来的战力加成值',
  `decorate` INT(11) NULL DEFAULT 0,
  `fighter` int(11) DEFAULT 0 NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_prayer_donate_log` (
  `user_id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `prayer_card` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `day_count` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `alliance_id_normal` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_promote_task_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `score` int(11) DEFAULT NULL,
  `rewards` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`),
  KEY `aid` (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_promote_task_act_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `type` int(11) NOT NULL,
  `score` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`),
  KEY `aid` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_protect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `ind` int(5) DEFAULT '0',
  `times` int(5) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_protect_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `level` int(5) DEFAULT '0',
  `death` int(5) DEFAULT '0',
  `wounded` int(5) DEFAULT '0',
  `log_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_push_noti` (
  `user_id` bigint(20) NOT NULL,
  `one_d_push` int(11) DEFAULT NULL,
  `three_d_push` int(11) DEFAULT NULL,
  `other_push` int(11) DEFAULT NULL,
  `client_zero_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_pve` (
  `user_id` bigint(20) NOT NULL,
  `monster_level` int(11) DEFAULT '-1',
  `refresh_npc4_time` int(11) DEFAULT '0',
  `npc4_count` int(11) DEFAULT '0',
  `challenge_count` int(11) NOT NULL DEFAULT '0',
  `last_refresh_challenge_count_time` int(11) NOT NULL DEFAULT '0',
  `rem_kill_remind` tinyint(1) DEFAULT '0',
  `rem_kill_today_times` int(11) DEFAULT '0',
  `rem_kill_last_refresh_time` int(11) DEFAULT '0',
  `rem_kill_pass_map` varchar(2000) DEFAULT '',
  `rem_kill_time_map` varchar(2000) DEFAULT '',
  `challenge_lvl` int(10) DEFAULT '-2',
  `challenge_power` bigint(20) DEFAULT '0',
  `low_npc` varchar(100) DEFAULT '' COMMENT '自动生成过的野怪的等级记录',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_pve_chapter` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_question` (
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `question_ids` varchar(1000) DEFAULT NULL,
  `last_refresh_time` int(11) DEFAULT '0',
  `question_index` int(11) DEFAULT '0',
  `right_count` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_random_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `task_id` int(11) NOT NULL,
  `finished_value` int(11) NOT NULL DEFAULT '0',
  `target_value` int(11) DEFAULT '0',
  `status` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_random_task_cycle` (
  `user_id` bigint(20) NOT NULL,
  `start_time` int(11) NOT NULL,
  `reward_id` int(11) NOT NULL,
  `last_task` varchar(200) NOT NULL DEFAULT '',
  `status` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_rem_kill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `stage` int(11) DEFAULT '-1',
  `soldiers` varchar(2000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_review_pop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `total_count` int(11) DEFAULT '0',
  `daily_count` int(11) DEFAULT '0',
  `review_pop_time` bigint(20) DEFAULT '0',
  `review_pop_type` int(11) DEFAULT '0',
  `value1` text,
  `value2` text,
  `value3` text,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_sea_shop` (
  `user_id` bigint(20) NOT NULL,
  `shop_buy` varchar(255) NOT NULL DEFAULT '',
  `user_buy` varchar(255) NOT NULL DEFAULT '',
  `shop_sell` varchar(255) NOT NULL DEFAULT '',
  `user_sell` varchar(255) NOT NULL DEFAULT '',
  `refresh_time` bigint(20) NOT NULL DEFAULT '0',
  `reset_times` bigint(20) NOT NULL DEFAULT '0',
  `last_reset_time` bigint(20) NOT NULL DEFAULT '0',
  `shop_exchange` int(11) NOT NULL DEFAULT '0',
  `user_exchange` varchar(255) NOT NULL DEFAULT '',
  `shop_exchange_str` varchar(255) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_shopin` (
  `user_id` bigint(20) NOT NULL,
  `refresh_time` int(11) DEFAULT '0',
  `total_num` int(11) DEFAULT '0',
  `free_num` int(11) DEFAULT '0',
  `food` int(11) DEFAULT '0',
  `food_num` int(11) DEFAULT '0',
  `oil` int(11) DEFAULT '0',
  `oil_num` int(11) DEFAULT '0',
  `rare_earth` int(11) DEFAULT '0',
  `rare_earth_num` int(11) DEFAULT '0',
  `iron` int(11) DEFAULT '0',
  `iron_num` int(11) DEFAULT '0',
  `high_energe_ore` int(11) NOT NULL DEFAULT '0',
  `high_energe_ore_num` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `state` int(11) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_switch` (
  `user_id` bigint(20) NOT NULL,
  `switches` varchar(1000) DEFAULT NULL,
  `last` bigint(20) DEFAULT '0',
  `auto_languages` varchar(255) DEFAULT NULL,
  `ahc` int(11) DEFAULT '0',
  `aht` int(11) DEFAULT '0',
  `hwt` varchar(255) DEFAULT '',
  `fvc` int(10) DEFAULT '0',
  `bvc` int(10) DEFAULT '0',
  `assistant_list` varchar(2000) DEFAULT '',
  `is_client_open_push` tinyint(4) DEFAULT '0' COMMENT '客户端打开推送功能，1为允许推送状态，0：关闭，默认关闭状态',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `tag` int(11) DEFAULT '0',
  `name` varchar(255) NOT NULL DEFAULT '',
  `description` varchar(2000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `line` int(11) DEFAULT NULL,
  `target` int(11) DEFAULT NULL,
  `cur_task` int(11) DEFAULT NULL,
  `tasks` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tech` (
  `user_id` bigint(20) NOT NULL,
  `techs` varchar(1000) DEFAULT NULL,
  `wears` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_undead` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `gid` int(11) NOT NULL,
  `count` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_vip` (
  `user_id` bigint(20) NOT NULL,
  `active_end_time` bigint(20) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `xp` int(11) DEFAULT NULL,
  `last_login_time` bigint(20) DEFAULT NULL,
  `login_times` int(11) DEFAULT NULL,
  `weekcard_xp` int(11) DEFAULT '0',
  `weekcard_time` int(11) DEFAULT '0',
  `vip_mail_time` bigint(20) DEFAULT '0',
  `weekcard_daily_next_reward_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_water_mons_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `today_times` int(11) DEFAULT '0',
  `last_attack_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `visit_npc_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` int(11) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `wall_info` (
  `user_id` bigint(20) unsigned NOT NULL,
  `hp` int(10) unsigned NOT NULL DEFAULT '0',
  `start_burn_time` int(11) DEFAULT '0',
  `finish_burn_time` int(11) DEFAULT '0',
  `burning` tinyint(3) unsigned NOT NULL DEFAULT '0',
  `puppet_map` varchar(1200) DEFAULT NULL,
  `level` int(10) DEFAULT '0',
  `start_recover_time` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `recovering` tinyint(3) DEFAULT '1',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `water_monster_node` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) unsigned NOT NULL,
  `gid` int(10) unsigned NOT NULL DEFAULT '0',
  `level` int(10) unsigned NOT NULL DEFAULT '0',
  `hp` double NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `worship_alliance` (
  `alliance_id` bigint(20) NOT NULL,
  `total_visit` int(11) NOT NULL DEFAULT '0',
  `today_visit` int(11) NOT NULL DEFAULT '0',
  `refresh_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `worship_user` (
  `user_id` bigint(20) NOT NULL,
  `visit_alliances` varchar(255) NOT NULL DEFAULT '',
  `refresh_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_landblock` (
  `user_id` bigint(20) NOT NULL,
  `open_blocks` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `tech_vehicle` (
  `user_id` bigint(20) unsigned NOT NULL,
  `techs` varchar(3000) NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `hero_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `star` int(11) DEFAULT NULL,
  `star_stage` int(11) DEFAULT NULL,
  `basic_skill_gid` int(11) DEFAULT NULL,
  `skills` varchar(255) DEFAULT NULL,
  `xp` int(11) DEFAULT NULL,
  `active_skill_id` bigint(20) DEFAULT '0',
  `skin_gid` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_gid` (`user_id`,`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `hero_skill_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_gid` (`user_id`,`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `hero_officer` (
  `user_id` bigint(20) NOT NULL,
  `hero_governor0` int(11) DEFAULT '0',
  `hero_governor1` int(11) DEFAULT '0',
  `hero_strategy0` int(11) DEFAULT '0',
  `hero_strategy1` int(11) DEFAULT '0',
  `hero_fight0` int(11) DEFAULT '0',
  `hero_fight1` int(11) DEFAULT '0',
  `hero_fight2` int(11) DEFAULT '0',
  `hero_fight3` int(11) DEFAULT '0',
  `hero_fight4` int(11) DEFAULT '0',
  `hero_fight5` int(11) DEFAULT '0',
  `hero_training0` INT(11) NULL DEFAULT 0,
  `hero_training1` INT(11) NULL DEFAULT 0,
  `hero_training2` INT(11) NULL DEFAULT 0,
  `hero_training3` INT(11) NULL DEFAULT 0,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `hero_recruit` (
  `user_id` bigint(20) NOT NULL,
  `refresh_time` bigint(20) DEFAULT NULL,
  `daily_free_common_count` int(11) DEFAULT NULL,
  `total_common_count` int(11) DEFAULT NULL,
  `total_senior_count` int(11) DEFAULT NULL,
  `param_c` int(11) DEFAULT NULL,
  `param_d` int(11) DEFAULT NULL,
  `param_e` int(11) DEFAULT NULL,
  `last_free_common_time` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_refugee` (
  `user_id` bigint(20) NOT NULL,
  `refresh_time` bigint(20) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `loss_count` int(11) DEFAULT NULL,
  `max_loss_count` int(11) DEFAULT NULL,  
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `world_stage` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `stage_level` int(11) DEFAULT NULL,
  `start_time` int(11) DEFAULT NULL,
  `begin_finish_time` int(11) DEFAULT NULL,
  `force_finish_time` int(11) DEFAULT NULL,
  `actual_finish_time` int(11) DEFAULT NULL,
  `finished` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `world_mission` (
  `id` bigint(20) NOT NULL,
  `current_num` bigint(20) DEFAULT NULL,
  `target1` bigint(20) DEFAULT NULL,
  `target2` bigint(20) DEFAULT NULL,
  `target3` bigint(20) DEFAULT NULL,
  `target4` bigint(20) DEFAULT NULL,
  `target5` bigint(20) DEFAULT NULL,
  `reward_ratio` float DEFAULT NULL,
  `target1_finishtime` int(11) DEFAULT NULL,
  `target2_finishtime` int(11) DEFAULT NULL,
  `target3_finishtime` int(11) DEFAULT NULL,
  `target4_finishtime` int(11) DEFAULT NULL,
  `target5_finishtime` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_world_mission_finished` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `reward_index` int(11) DEFAULT NULL,
  `target` double DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `tech_defence_tower` (
  `user_id` bigint(20) unsigned NOT NULL,
  `techs` varchar(3000) NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_stage_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `task_id` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `cur_val` bigint(20) DEFAULT NULL,
  `tar_val` bigint(20) DEFAULT NULL,
  `guide` tinyint(1) DEFAULT NULL,
  `task_r` tinyint(1) DEFAULT NULL,
  `group_r` tinyint(1) DEFAULT NULL,
  `conf_version` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `task_id` (`task_id`) USING BTREE,
  KEY `group_id` (`group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `buff_building_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`) USING BTREE,
  UNIQUE KEY `nodeid` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `vice_city_war` (
  `id` int(11) NOT NULL,
  `status` tinyint(2) DEFAULT NULL,
  `start_war_time` int(11) DEFAULT NULL,
  `city_winners` varchar(400) DEFAULT NULL,
  `scores` varchar(400) DEFAULT NULL,
  `finish_war_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `mail_vice_city_war_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `alliance_short_name` varchar(255) NOT NULL DEFAULT '',
  `alliance_full_name` varchar(255) NOT NULL DEFAULT '',
  `win` tinyint(1) DEFAULT '0',
  `score` int(11) DEFAULT NULL,
  `occupied_city_gid` int(11) DEFAULT NULL,
  `occupied_city_name` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_landblock_battle` (
  `user_id` bigint(20) NOT NULL,
  `block_id` int(11) DEFAULT NULL,
  `data` mediumtext,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `main_city_level_time` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `level` tinyint(3) unsigned NOT NULL,
  `finish_time` int(10) unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_power_act_info` (
  `activity_id` bigint(20) NOT NULL,
  `owner_id` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`activity_id`),
  KEY `owner_id` (`owner_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_power_act_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `rank` int(11) DEFAULT '0',
  `power` bigint(20) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_power_act_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `cur_val` bigint(20) DEFAULT '0',
  `tar_val` bigint(20) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_open_power` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `cate` int(11) DEFAULT '0',
  `v1` varchar(3000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_realm_task_idx` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `task_id` int(11) DEFAULT '0',
  `cur_val` int(11) DEFAULT '0',
  `tar_val` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  `uid` bigint(20) DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `user_realm_task_act` (
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `days` int(11) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_bind_channel` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `channel` varchar(100) DEFAULT NULL,
  `ch_uid` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`),
  KEY `ch` (`channel`),
  KEY `cid` (`ch_uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_world_stage_force_finish` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `stage_level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_world_stage_finish` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `stage_level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `week_card_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  `last_reward_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_weekcard_vip` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `v1` varchar(1000) DEFAULT NULL,
  `v2` varchar(1000) DEFAULT NULL,
  `v3` varchar(1000) DEFAULT NULL,
  `cate` int(10) DEFAULT '0',
  `v4` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_payment_record` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `payment_record` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `package_name` varchar(1000) DEFAULT NULL,
  `payment_type` int(10) DEFAULT '0',
  `mojo` int(10) DEFAULT '0',
  `free_mojo` int(10) DEFAULT '0',
  `week_card_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tutor_stat` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `group_value_str` varchar(32) DEFAULT NULL,
  `step` varchar(32) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `uid` (`user_id`),
  KEY `time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `topic_comment_text_translate` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `comment_id` bigint(20) DEFAULT NULL,
  `tran_lan` int(10) DEFAULT '0',
  `tran_text` longtext,
  `from_client` TINYINT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `comment_id` (`comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `topic_content_text_translate` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `content_id` bigint(20) DEFAULT NULL,
  `tran_lan` int(10) DEFAULT '0',
  `tran_text` longtext,
  `from_client` TINYINT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `content_id` (`content_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_prosper_level_change` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `old_level` int(11) DEFAULT '0',
  `new_level` int(11) DEFAULT '0',  
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_open_function` (
  `user_id` bigint(20) unsigned NOT NULL,
  `steps` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `vice_city_chief` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) NOT NULL,
  `chief_id` bigint(20) NOT NULL,
  `chief_name` varchar(255) DEFAULT '',
  `chief_time` int(11) DEFAULT '0',
  `packages` varchar(1000) NOT NULL DEFAULT '',
  `start_time` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `city_gid` bigint(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `vicecity_package_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  `use_time` int(11) NOT NULL DEFAULT '0',
  `chief_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_vicecity_gift` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `chief_id` bigint(255) DEFAULT NULL,
  `chief_name` varchar(255) NOT NULL DEFAULT '',
  `gift_gid` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cycle_group_act_kill_record` (
  `user_id` bigint(20) NOT NULL,
  `num` int(11) DEFAULT NULL,
  `value` longtext,
  `ip_map` longtext COMMENT '基于IP的重复次数记录',
  `dev_map` longtext COMMENT '基于设备IP的重复次数记录',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_vicecity_set_chief` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `buffs` varchar(1000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_kingdom_vicecity_open` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `start_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_first_pay_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `payment_type` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  `month_card` int(11) DEFAULT '0',
  `fade_card` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `high_energe_ore_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `nodeid` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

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
  `level_1_1` int(11) DEFAULT '-1',
  `level_1_2` int(11) DEFAULT '-1',
  `level_2_1` int(11) DEFAULT '-1',
  `level_2_2` int(11) DEFAULT '-1',
  `level_3_1` int(11) DEFAULT '-1',
  `level_3_2` int(11) DEFAULT '-1',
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
  PRIMARY KEY (`id`)
)ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `batch_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `target_id` bigint(20) DEFAULT NULL,
  `operation_type` int(11) DEFAULT '0',
  `value` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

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

CREATE TABLE `operate_bubble_buff_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `shield1` bigint(20) DEFAULT '0',
  `shield1_add` bigint(20) DEFAULT '0',
  `shield1_use` bigint(20) DEFAULT '0',
  `shield2` bigint(20) DEFAULT '0',
  `shield2_add` bigint(20) DEFAULT '0',
  `shield2_use` bigint(20) DEFAULT '0',
  `shield3` bigint(20) DEFAULT '0',
  `shield3_add` bigint(20) DEFAULT '0',
  `shield3_use` bigint(20) DEFAULT '0',
  `shield4` bigint(20) DEFAULT '0',
  `shield4_add` bigint(20) DEFAULT '0',
  `shield4_use` bigint(20) DEFAULT '0',
  `fog1` bigint(20) DEFAULT '0',
  `fog1_add` bigint(20) DEFAULT '0',
  `fog1_use` bigint(20) DEFAULT '0',
  `fog2` bigint(20) DEFAULT '0',
  `fog2_add` bigint(20) DEFAULT '0',
  `fog2_use` bigint(20) DEFAULT '0',
  `fog3` bigint(20) DEFAULT '0',
  `fog3_add` bigint(20) DEFAULT '0',
  `fog3_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `operate_war_buff_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `atk1` bigint(20) DEFAULT '0',
  `atk1_add` bigint(20) DEFAULT '0',
  `atk1_use` bigint(20) DEFAULT '0',
  `atk2` bigint(20) DEFAULT '0',
  `atk2_add` bigint(20) DEFAULT '0',
  `atk2_use` bigint(20) DEFAULT '0',
  `atk3` bigint(20) DEFAULT '0',
  `atk3_add` bigint(20) DEFAULT '0',
  `atk3_use` bigint(20) DEFAULT '0',
  `atk_plus` bigint(20) DEFAULT '0',
  `atk_plus_add` bigint(20) DEFAULT '0',
  `atk_plus_use` bigint(20) DEFAULT '0',
  `hp1` bigint(20) DEFAULT '0',
  `hp1_add` bigint(20) DEFAULT '0',
  `hp1_use` bigint(20) DEFAULT '0',
  `hp2` bigint(20) DEFAULT '0',
  `hp2_add` bigint(20) DEFAULT '0',
  `hp2_use` bigint(20) DEFAULT '0',
  `hp3` bigint(20) DEFAULT '0',
  `hp3_add` bigint(20) DEFAULT '0',
  `hp3_use` bigint(20) DEFAULT '0',
  `hp_plus` bigint(20) DEFAULT '0',
  `hp_plus_add` bigint(20) DEFAULT '0',
  `hp_plus_use` bigint(20) DEFAULT '0',
  `expand1` bigint(20) DEFAULT '0',
  `expand1_add` bigint(20) DEFAULT '0',
  `expand1_use` bigint(20) DEFAULT '0',
  `expand2` bigint(20) DEFAULT '0',
  `expand2_add` bigint(20) DEFAULT '0',
  `expand2_use` bigint(20) DEFAULT '0',
  `expand_plus` bigint(20) DEFAULT '0',
  `expand_plus_add` bigint(20) DEFAULT '0',
  `expand_plus_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `operate_farm_buff_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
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
  `farm1` bigint(20) DEFAULT '0',
  `farm1_add` bigint(20) DEFAULT '0',
  `farm1_use` bigint(20) DEFAULT '0',
  `farm2` bigint(20) DEFAULT '0',
  `farm2_add` bigint(20) DEFAULT '0',
  `farm2_use` bigint(20) DEFAULT '0',
  `farm3` bigint(20) DEFAULT '0',
  `farm3_add` bigint(20) DEFAULT '0',
  `farm3_use` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `operate_vip_buff_log` (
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
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `user_visitnpc_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `today_times` int(11) DEFAULT '0',
  `last_attack_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_world_boss_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `num` int(11) DEFAULT '0',
  `damage` bigint(20) DEFAULT '0',
  `today_times` int(11) DEFAULT '0',
  `last_attack_time` int(11) DEFAULT '0',
  `activity_type` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_pve_world_boss` (
  `id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `death_solider` int(5) DEFAULT '0',
  `wounded_solider` int(5) DEFAULT '0',
  `kill_solider` int(5) DEFAULT '0',
  `survival_solider` int(5) DEFAULT '0',
  `total_power` int(5) DEFAULT '0',
  `lose_power` int(5) DEFAULT '0',
  `loc_gid` int(5) DEFAULT '0',
  `server_id` INT(11) DEFAULT 0 NOT NULL,
  `loc_x` int(5) NOT NULL,
  `loc_y` int(5) NOT NULL,
  `loc_level` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  `attackers_tech` varchar(2000) NOT NULL DEFAULT '',
  `activity_id` bigint(20) DEFAULT NULL,
  `activity_num` int(11) DEFAULT NULL,
  `damage` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_world_boss_rank` (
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
  `activity_num` int(11) NOT NULL DEFAULT '0',
  `rank` int(11) NOT NULL DEFAULT '0',
  `activity_type` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `gold_farmer_alli` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `name` varchar(100) DEFAULT '',
  `alliance_id` bigint(20) DEFAULT '0',
  `alli_full` varchar(100) DEFAULT '',
  `alli_short` varchar(100) DEFAULT '',
  `device_id` varchar(100) DEFAULT '',
  `ip` varchar(100) DEFAULT '',
  `user_lvl` int(11) DEFAULT '0',
  `city_lvl` int(11) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `server_id` int(11) DEFAULT '0',
  `join_alli` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `gold_farmer_collect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `name` varchar(100) DEFAULT '',
  `alliance_id` bigint(20) DEFAULT '0',
  `alli_full` varchar(100) DEFAULT '',
  `alli_short` varchar(100) DEFAULT '',
  `device_id` varchar(100) DEFAULT '',
  `ip` varchar(100) DEFAULT '',
  `user_lvl` int(11) DEFAULT '0',
  `city_lvl` int(11) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `server_id` int(11) DEFAULT '0',
  `city_node` bigint(20) DEFAULT '0',
  `farm_node` bigint(20) DEFAULT '0',
  `food` bigint(20) DEFAULT '0',
  `oil` bigint(20) DEFAULT '0',
  `rare_earth` bigint(20) DEFAULT '0',
  `iron` bigint(20) DEFAULT '0',
  `mojo` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `gold_farmer_locate` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `name` varchar(100) DEFAULT '',
  `alliance_id` bigint(20) DEFAULT '0',
  `alli_full` varchar(100) DEFAULT '',
  `alli_short` varchar(100) DEFAULT '',
  `device_id` varchar(100) DEFAULT '',
  `ip` varchar(100) DEFAULT '',
  `user_lvl` int(11) DEFAULT '0',
  `city_lvl` int(11) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `server_id` int(11) DEFAULT '0',
  `move_type` int(10) DEFAULT '0',
  `from_node` bigint(20) DEFAULT '0',
  `to_node` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `gold_farmer_name` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `name` varchar(100) DEFAULT '',
  `alliance_id` bigint(20) DEFAULT '0',
  `alli_full` varchar(100) DEFAULT '',
  `alli_short` varchar(100) DEFAULT '',
  `device_id` varchar(100) DEFAULT '',
  `ip` varchar(100) DEFAULT '',
  `user_lvl` int(11) DEFAULT '0',
  `city_lvl` int(11) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `server_id` int(11) DEFAULT '0',
  `old_name` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `gold_farmer_rob` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `atk_id` bigint(20) DEFAULT '0',
  `atk_ip` varchar(100) DEFAULT '',
  `atk_name` varchar(100) DEFAULT '',
  `atk_device_id` varchar(100) DEFAULT '',
  `atk_online` int(11) DEFAULT '0',
  `atk_user_lvl` int(11) DEFAULT '0',
  `atk_city_lvl` int(11) DEFAULT '0',
  `atk_alli_id` bigint(20) DEFAULT '0',
  `atk_alli_full` varchar(100) DEFAULT '',
  `atk_alli_short` varchar(100) DEFAULT '',
  `atk_server` int(11) DEFAULT '0',
  `atk_node` bigint(20) DEFAULT '0',
  `atk_survive` bigint(20) DEFAULT '0',
  `atk_death` bigint(20) DEFAULT '0',
  `atk_wound` bigint(20) DEFAULT '0',
  `atk_kill` bigint(20) DEFAULT '0',
  `atk_power` bigint(20) DEFAULT '0',
  `def_id` bigint(20) DEFAULT '0',
  `def_ip` varchar(100) DEFAULT '',
  `def_name` varchar(100) DEFAULT '',
  `def_device_id` varchar(100) DEFAULT '',
  `def_online` int(11) DEFAULT '0',
  `def_user_lvl` int(11) DEFAULT '0',
  `def_city_lvl` int(11) DEFAULT '0',
  `def_alli_id` bigint(20) DEFAULT '0',
  `def_alli_full` varchar(100) DEFAULT '',
  `def_alli_short` varchar(100) DEFAULT '',
  `def_server` int(11) DEFAULT '0',
  `def_node` bigint(20) DEFAULT '0',
  `def_survive` bigint(20) DEFAULT '0',
  `def_death` bigint(20) DEFAULT '0',
  `def_wound` bigint(20) DEFAULT '0',
  `def_kill` bigint(20) DEFAULT '0',
  `def_power` bigint(20) DEFAULT '0',
  `food` bigint(20) DEFAULT '0',
  `oil` bigint(20) DEFAULT '0',
  `rare_earth` bigint(20) DEFAULT '0',
  `iron` bigint(20) DEFAULT '0',
  `quick_fight` int(10) DEFAULT '0',
  `win` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `atk_id` (`atk_id`) USING BTREE,
  KEY `def_id` (`def_id`) USING BTREE,
  KEY `win` (`win`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;


CREATE TABLE `gold_farmer_march` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `name` varchar(100) DEFAULT '',
  `alliance_id` bigint(20) DEFAULT '0',
  `alli_full` varchar(100) DEFAULT '',
  `alli_short` varchar(100) DEFAULT '',
  `device_id` varchar(100) DEFAULT '',
  `ip` varchar(100) DEFAULT '',
  `user_lvl` int(11) DEFAULT '0',
  `city_lvl` int(11) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `server_id` int(11) DEFAULT '0',
  `from_node` bigint(20) DEFAULT '0',
  `to_node` bigint(20) DEFAULT '0',
  `dest_node` bigint(20) DEFAULT '0',
  `march_type` int(10) DEFAULT '0',
  `march_time` int(10) DEFAULT '0',
  `soldiers` varchar(2000) DEFAULT NULL,
  `soldier_count` int(10) DEFAULT '0',
  `troop_id` bigint(20) DEFAULT '0',
  `create_troop` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `operate_troop_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `losePower` bigint(20) DEFAULT '0',
  `raisePower` bigint(20) DEFAULT '0',
  `loseTroop` bigint(20) DEFAULT '0',
  `woundTroop` bigint(20) DEFAULT '0',
  `addTroop` bigint(20) DEFAULT '0',
  `dead1` bigint(20) DEFAULT '0',
  `dead2` bigint(20) DEFAULT '0',
  `dead3` bigint(20) DEFAULT '0',
  `dead4` bigint(20) DEFAULT '0',
  `dead5` bigint(20) DEFAULT '0',
  `dead6` bigint(20) DEFAULT '0',
  `dead7` bigint(20) DEFAULT '0',
  `dead8` bigint(20) DEFAULT '0',
  `dead9` bigint(20) DEFAULT '0',
  `dead10` bigint(20) DEFAULT '0',
  `dead11` bigint(20) DEFAULT '0',
  `dead12` bigint(20) DEFAULT '0',
  `dead13` bigint(20) DEFAULT '0',
  `wound1` bigint(20) DEFAULT '0',
  `wound2` bigint(20) DEFAULT '0',
  `wound3` bigint(20) DEFAULT '0',
  `wound4` bigint(20) DEFAULT '0',
  `wound5` bigint(20) DEFAULT '0',
  `wound6` bigint(20) DEFAULT '0',
  `wound7` bigint(20) DEFAULT '0',
  `wound8` bigint(20) DEFAULT '0',
  `wound9` bigint(20) DEFAULT '0',
  `wound10` bigint(20) DEFAULT '0',
  `wound11` bigint(20) DEFAULT '0',
  `wound12` bigint(20) DEFAULT '0',
  `wound13` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_diligence` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `gid` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `current_value` bigint(20) DEFAULT NULL,
  `refresh_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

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
  `layer` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`,`rewarded`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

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
  `fight_count_list` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `alliance` (`alliance_id`,`activity_id`,`boss_week`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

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

CREATE TABLE `operate_sea_shop2_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',
  `price` int(11) DEFAULT '0',
  `op_type` INT(11) NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_level_up` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `level` int(11) unsigned DEFAULT '0',
  `member_max_count` int(11) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_daily_boss_progress` (
  `alliance_id` bigint(20) unsigned NOT NULL,
  `current_index` int(10) unsigned NOT NULL,
  `hp_percent` double unsigned NOT NULL,
  `current_kill_count` int(10) unsigned NOT NULL,
  `battle_users` varchar(10000) DEFAULT NULL,
  `final_kill_time` int(10) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `fight_count` int(11) DEFAULT NULL,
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
  `gid` int(11) DEFAULT '0',
  `damage_threshold` int(11) DEFAULT '0',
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


CREATE TABLE `fade_card` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  `last_reward_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `mail_rank_icon_box` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `rank` int(11) NOT NULL DEFAULT '0',
  `rank_type` int(11) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_daily_boss_win` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `boss_index` int(11) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `rank_data` varchar(5000) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_batch_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `operation_type` int(11) DEFAULT '0',
  `value` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_batch_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `operation_type` int(11) DEFAULT '0',
  `value` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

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
  `level_7` int(11) DEFAULT '0',
  `level_8` int(11) DEFAULT '0',
  `level_9` int(11) DEFAULT '0',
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
  `pool_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_lucky_draw_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `item_types` varchar(1000) DEFAULT '',
  `item_data` varchar(5000) DEFAULT '0',
  `taken_pos` varchar(1000) DEFAULT '0',
  `special_taken_count` varchar(1000) DEFAULT NULL,
  `special2_taken_count` varchar(1000) DEFAULT NULL,
  `special_pool_id` int(11) DEFAULT '0',
  `total_multiple` int(11) DEFAULT '0',
  `total_round` int(11) DEFAULT '0',
  `total_item_count` int(11) DEFAULT '0',
  `total_mojo_item_count` int(11) DEFAULT '0',
  `total_take_count` int(11) DEFAULT '0',
  `total_normal_count` int(11) DEFAULT '0',
  `remind_mail` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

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
  `gid` int(11) DEFAULT NULL,
  `pool_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `activity_pos` (`activity_id`,`pool_id`,`select_pos`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_agenda` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `modify_time` int(11) DEFAULT '0',
  `expire_time` int(11) DEFAULT '0',
  `title` varchar(100) CHARACTER SET utf8mb4 DEFAULT NULL,
  `content` varchar(1000) CHARACTER SET utf8mb4 DEFAULT NULL,
  `need_offline_message` tinyint(4) DEFAULT '0',
  `send_offline_message` tinyint(4) DEFAULT '0',
  `title_text_id` int(11) DEFAULT '0',
  `content_text_id` int(11) DEFAULT '0',
  `istop` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_accumulate_payment_item_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `total_mojo` int(11) DEFAULT NULL,
  `total_reward` int(11) DEFAULT NULL,
  `take_reward` int(11) DEFAULT NULL,
  `take_rewards` varchar(1000) DEFAULT NULL,
  `send_reward_mail` tinyint(4) DEFAULT NULL,
  `send_mail_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_accumulate_payment_item_reward` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `activity_id` bigint(20) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_info_af` (
  `user_id` bigint(20) NOT NULL,
  `create_time` int(11) DEFAULT NULL,
  `appsflyer_device_id` varchar(100) DEFAULT NULL,
  `media_source` varchar(100) DEFAULT NULL,
  `platform` varchar(100) DEFAULT NULL,
  `af_channel` varchar(100) DEFAULT NULL,
  `agency` varchar(1000) DEFAULT NULL,
  `advertising_id` varchar(100) DEFAULT NULL,
  `idfa` varchar(100) DEFAULT NULL,
  `valid` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `media_source` (`media_source`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alli_battle_appointment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `atk` varchar(1000) DEFAULT '',
  `def` varchar(1000) DEFAULT '',
  `send` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `mail_alli_battle_appointment` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT '0',
  `atk` varchar(1000) DEFAULT '',
  `def` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_gif_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gif` int(5) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `gif` (`gif`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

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
  `attack_score` bigint(20) DEFAULT NULL,
  `defence_score` bigint(20) DEFAULT NULL,
  `wound_soldier` varchar(5000) DEFAULT NULL,
  `return_wound_soldier` tinyint(4) DEFAULT '0',
  `return_wound_time` bigint(20) DEFAULT NULL,
  `cure_soldier` varchar(5000) DEFAULT NULL,
  `cure_finish_time` bigint(20) DEFAULT NULL,
  `attack_record` longtext,
  `user_city_level` int(11) DEFAULT NULL,
  `task_level` int(11) DEFAULT NULL,
  `finish_targets` varchar(100) DEFAULT NULL,
  `ip_map` longtext,
  `dev_map` longtext,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_continue_pay_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `days` int(11) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `cur_pay` int(11) DEFAULT '0',
  `max_pay` int(11) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0',
  `reward_day` int(10) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `troop_info_delete` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `troop_id` bigint(20) NOT NULL,
  `date_id` int(11) NOT NULL DEFAULT '0',
  `server_id` int(11) NOT NULL DEFAULT '0',
  `delete_time` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `troop_id` (`troop_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `diamond_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_equip_diamod_open` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_auction_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `auction_itemid` bigint(20) unsigned NOT NULL,
  `price` int(11) DEFAULT '0',
  `price_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_auction_history` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `history_type` int(11) unsigned NOT NULL,
  `price` int(11) DEFAULT '0',
  `history_time` int(11) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_auction_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` int(11) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_auction_item` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) unsigned NOT NULL,
  `gid` int(11) NOT NULL DEFAULT '0',
  `buyout_price` int(11) NOT NULL DEFAULT '0',
  `current_price` int(11) NOT NULL DEFAULT '0',
  `current_userid` bigint(20) DEFAULT '0',
  `start_time` int(11) NOT NULL,
  `finish_time` int(11) NOT NULL,
  `current_turn` int(11) NOT NULL DEFAULT '0',
  `reward_send` int(11) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`) USING BTREE  
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_auction_deal` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `buyout` int(11) DEFAULT '0',
  `deal_price` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_auction_gold_return` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `itemid` bigint(20) NOT NULL,
  `item_gid` int(11) NOT NULL,
  `gold` int(11) NOT NULL DEFAULT '0',
  `auction_reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_lottery10_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `refresh_time` bigint(20) DEFAULT '0',
  `refresh_num` int(10) DEFAULT '0',
  `conf_id` int(10) DEFAULT '0',
  `lottery_num` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tower_defence` (
  `user_id` bigint(20) NOT NULL,
  `last_level` int(11) DEFAULT '0',
  `secret_key` varchar(100) DEFAULT NULL,
  `last_fight_time` int(11) DEFAULT NULL,
  `last_view_time` int(11) DEFAULT NULL,
  `need_remind` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tower_defence_level` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `star` int(11) DEFAULT '0',
  `reward_star` int(11) DEFAULT '0',
  `pass_city_level` int(11) DEFAULT NULL,
  `pass_fight_count` int(11) DEFAULT NULL,
  `pass_3star_fight_count` int(11) DEFAULT NULL,
  `pass_add_tech_total` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user` (`user_id`,`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tower_defence_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `star` int(11) DEFAULT '0',
  `fight_time` float DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `win` tinyint(4) DEFAULT NULL,
  `summary` varchar(1000) DEFAULT NULL,
  `wave` int(11) DEFAULT NULL,
  `client_add_tech` int(11) DEFAULT NULL,
  `server_add_tech` int(11) DEFAULT NULL,
  `max_normal_level` int(11) DEFAULT NULL,
  `normal_level_star` int(11) DEFAULT NULL,
  `max_diff_level` int(11) DEFAULT NULL,
  `diff_level_star` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`),
  KEY `create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_survey_ans_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `quest_id` int(11) DEFAULT '0',
  `answer_id` int(11) DEFAULT '0',
  `answer_str` text,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `user_survey_que_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `quest_id` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `space_war_battle_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `kill_count` bigint(20) NOT NULL DEFAULT '0',
  `dead_count` bigint(20) NOT NULL DEFAULT '0',
  `atk_win` bigint(20) NOT NULL DEFAULT '0',
  `def_win` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_war_kill_flag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `war_time` bigint(20) NOT NULL DEFAULT '0',
  `user_server_id` int(10) NOT NULL DEFAULT '0',
  `battle_server_id` int(10) NOT NULL DEFAULT '0',
  `kill_count` bigint(20) NOT NULL DEFAULT '0',
  `wound_count` bigint(20) NOT NULL DEFAULT '0',
  `dead_Count` bigint(20) NOT NULL DEFAULT '0',
  `titan_dmg` double DEFAULT '0',
  `warplane_dmg` double DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_server_id` (`user_server_id`) USING BTREE,
  KEY `battle_server_id` (`battle_server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `hero_active_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `hero_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `state` int(11) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `can_use_time` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `hero_gid` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_gid` (`user_id`,`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_td_endless` (
  `user_id` bigint(20) NOT NULL,
  `fight_count` int(11) DEFAULT NULL,
  `refresh_time` int(11) DEFAULT NULL,
  `max_score` int(11) DEFAULT NULL,
  `last_wave` int(11) DEFAULT '0',
  `secret_key` varchar(100) DEFAULT NULL,
  `hp` int(11) DEFAULT NULL,
  `money` int(11) DEFAULT NULL,
  `current_score` int(11) DEFAULT NULL,
  `tower_data` varchar(2000) DEFAULT NULL,
  `item_data` varchar(1000) DEFAULT NULL,
  `selected_item_data` varchar(1000) DEFAULT NULL,
  `rewards` varchar(1000) DEFAULT NULL,
  `refresh_rewards` varchar(1000) DEFAULT NULL,
  `refresh_count` int(11) DEFAULT NULL,
  `wave_monsters` varchar(1000) DEFAULT NULL,
  `wave_entrance` varchar(1000) DEFAULT NULL,
  `max_wave` int(11) DEFAULT '0',
  `total_refresh_cost` int(11) DEFAULT '0',
  `total_fight_count` int(11) DEFAULT '0',
  `start_fight_time` int(11) DEFAULT '0',
  `last_fight_time` int(11) DEFAULT '0',
  `battle_time` float DEFAULT '0',
  `total_battle_time` float DEFAULT '0',
  `weekrank_reward` tinyint(4) DEFAULT '0',
  `born_item_data` varchar(1000) DEFAULT NULL,
  `selected_born_item_data` varchar(1000) DEFAULT NULL,
  `powers` varchar(256) DEFAULT NULL COMMENT '顺序：buildingPower,techPower,heroPower,eqipPower',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_td_endless_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `level` int(11) DEFAULT '0',
  `win` tinyint(4) DEFAULT '0',
  `wave` int(11) DEFAULT '0',
  `max_wave` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `max_score` int(11) DEFAULT '0',
  `battle_time` int(11) DEFAULT '0',
  `total_battle_time` int(11) DEFAULT '0',
  `total_fight_count` int(11) DEFAULT '0',
  `refresh_cost` int(11) DEFAULT '0',
  `total_refresh_cost` int(11) DEFAULT '0',
  `start_fight_time` int(11) DEFAULT '0',
  `finish_fight_time` int(11) DEFAULT '0',
  `power` int(11) DEFAULT '0',
  `cheater` tinyint(4) DEFAULT '0',
  `skip_fight` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`) USING BTREE,
  KEY `start_fight_time` (`start_fight_time`)
) ENGINE=InnoDB AUTO_INCREMENT=627 DEFAULT CHARSET=utf8;

CREATE TABLE `user_endless_shop` (
  `user_id` bigint(20) NOT NULL,
  `shop_item_gids` varchar(255) NOT NULL DEFAULT '',
  `shop_item_buy_counts` varchar(255) NOT NULL DEFAULT '',
  `last_reset_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_td_endless_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `week_start_time` int(11) DEFAULT '0',
  `max_score` int(11) DEFAULT '0',
  `max_score_time` int(11) DEFAULT '0',
  `rank` int(11) DEFAULT '0',
  `get_reward` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`week_start_time`),
  KEY `week` (`week_start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `server_bind_phone` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `phone` varchar(45) DEFAULT '',
  `bind_time` bigint(20) unsigned NOT NULL,
  `bind_num` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `hero_skill_use_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `skill_id` bigint(20) DEFAULT NULL,
  `skill_gid` int(11) DEFAULT NULL,
  `start_time` int(11) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `hero_skill_effect_count_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `skill_gid` int(11) DEFAULT NULL,
  `effect_gid` int(11) DEFAULT NULL,
  `trigger_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_farm_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(10) DEFAULT '0',
  `x` int(10) DEFAULT '0',
  `y` int(10) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `operate_upgrade_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(10) DEFAULT '0',
  `build_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `td_endless_week_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `week_start_time` int(11) DEFAULT '0',
  `rank_finish` tinyint(11) DEFAULT '0',
  `rank_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `week_start_time` (`week_start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operation_worldbossnew_item_stat` (
  `id` bigint(20) NOT NULL,
  `lv1_count` int(11) DEFAULT '0',
  `lv2_count` int(11) DEFAULT '0',
  `lv3_count` int(11) DEFAULT '0',
  `lv4_count` int(11) DEFAULT '0',
  `lv5_count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_battle_ext_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `attack_alliance_daily_boss` int(11) DEFAULT '0',
  `kill_alliance_daily_boss` int(11) DEFAULT '0',
  `v1` int(11) DEFAULT '0',
  `v2` int(11) DEFAULT '0',
  `v3` int(11) DEFAULT '0',
  `v4` int(11) DEFAULT '0',
  `v5` int(11) DEFAULT '0',
  `v6` int(11) DEFAULT '0',
  `v7` int(11) DEFAULT '0',
  `v8` int(11) DEFAULT '0',
  `v9` int(11) DEFAULT '0',
  `v10` int(11) DEFAULT '0',
  `survial_war` tinyint(1) DEFAULT '0',
  `v11` tinyint(1) DEFAULT '0',
  `v12` tinyint(1) DEFAULT '0',
  `v13` tinyint(1) DEFAULT '0',
  `v14` tinyint(1) DEFAULT '0',
  `v15` tinyint(1) DEFAULT '0',
  `v16` tinyint(1) DEFAULT '0',
  `v17` tinyint(1) DEFAULT '0',
  `v18` tinyint(1) DEFAULT '0',
  `v19` tinyint(1) DEFAULT '0',
  `v20` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_info_merge` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `king_id` bigint(20) NOT NULL,
  `king_time` int(11) DEFAULT '0',
  `merge_server_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `king_id` (`king_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `startup_shield_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create_time` bigint(20) DEFAULT '0',
  `duration` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `valid` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `vn_payment_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `time` bigint(20) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `order_id` varchar(45) DEFAULT NULL,
  `amount` float DEFAULT NULL,
  `currency` varchar(45) DEFAULT NULL,
  `payment_type` varchar(200) DEFAULT NULL,
  `merchant` varchar(200) DEFAULT NULL,
  `request_time` bigint(20) DEFAULT NULL,
  `trace_id` varchar(200) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `sign` varchar(500) DEFAULT NULL,
  `vn_amount` float DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `gid` (`gid`),
  KEY `uid` (`user_id`),
  KEY `oid` (`order_id`),
  KEY `t` (`time`),
  KEY `rt` (`request_time`),
  KEY `st` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_first_record` (
  `id` bigint(20) unsigned NOT NULL,
  `state` int(10) unsigned NOT NULL,
  `first_time` bigint(20) unsigned NOT NULL,
  `sand_box` tinyint(1) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_laba_activity_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `reward_time` int(10) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `level` int(10) DEFAULT '0',
  `count` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_push_callback` (
  `id` bigint(20) NOT NULL,
  `push_day` int(11) NOT NULL DEFAULT '0',
  `push_reward_day` int(11) DEFAULT '0',
  `comeback_state` int(11) DEFAULT '0',
  `comeback_city_level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_ai_invite` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(5) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ;

CREATE TABLE `alliance_ai_invite_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `pre_member_num` int(11) DEFAULT NULL,
  `pre_score` int(11) DEFAULT NULL,
  `language_invites` varchar(2000) DEFAULT NULL,
  `language_joins` varchar(2000) DEFAULT NULL,
  `other_invites` varchar(2000) DEFAULT NULL,
  `other_joins` varchar(2000) DEFAULT NULL,
  `invite_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_reparation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `state` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT NULL,
  `helpers` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `userId` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_user_reparation` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `attacker_name` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_td_info` (
  `user_id` bigint(20) NOT NULL,
  `count` int(11) NOT NULL DEFAULT '0',
  `next_start_time` int(11) NOT NULL DEFAULT '0',
  `secret_key` varchar(100) DEFAULT NULL,
  `cur_level` int(11) DEFAULT '1',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_td_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `point` int(11) DEFAULT '0',
  `cur_level` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `log_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_continue_acc_payment_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `total_mojo` int(10) unsigned NOT NULL,
  `mojo_reward` varchar(1000) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `u_act` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_marchspeed_package` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `message` varchar(500) DEFAULT NULL,
  `chat_id` bigint(20) DEFAULT NULL,
  `package_gid` int(11) DEFAULT NULL,
  `package_level` int(11) DEFAULT NULL,
  `left_count` int(11) DEFAULT NULL,
  `data` varchar(5000) DEFAULT NULL,
  `invalid` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `finish_time` (`finish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `browse_package_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `act_type` int(11) DEFAULT NULL,
  `active` int(11) DEFAULT NULL,
  `now_time` bigint(20) DEFAULT NULL,
  `open_time` int(11) DEFAULT NULL,
  `close_time` int(11) DEFAULT NULL,
  `data_time` int(11) DEFAULT NULL,
  `times` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_push_callback_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `loss_day` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `reward_state` int(11) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `zombie_pet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `health_level` int(11) DEFAULT '0',
  `health_exp` int(11) DEFAULT '0',
  `intimacy_level` int(11) DEFAULT NULL,
  `intimacy_exp` int(11) DEFAULT NULL,
  `name` varchar(100) NOT NULL DEFAULT '',
  `free_heal_count` int(11) DEFAULT NULL,
  `last_free_heal_time` int(11) DEFAULT NULL,
  `gold_heal_count` int(11) DEFAULT NULL,
  `free_intimacy_count` int(11) DEFAULT NULL,
  `last_free_intimacy_time` int(11) DEFAULT NULL,
  `gift_intimacy_count` int(11) DEFAULT NULL,
  `explore_status` int(11) DEFAULT NULL,
  `explore_startTime` int(11) DEFAULT NULL,
  `explore_end_time` int(11) DEFAULT NULL,
  `explore_count` int(11) DEFAULT NULL,
  `explore_free_refresh_count` int(11) DEFAULT NULL,
  `explore_gold_refresh_count` int(11) DEFAULT NULL,
  `last_explore_reward_refresh_time` int(11) DEFAULT NULL,
  `explore_reward_quality` int(11) DEFAULT NULL,
  `explore_reward_gid` int(11) DEFAULT NULL,
  `explore_rewards` varchar(1000) DEFAULT NULL,
  `last_operate_time` int(11) DEFAULT '0',
  `total_free_heal_count` int(11) DEFAULT '0',
  `change_name_count` int(11) DEFAULT '0',
  `touch_intimacy_exp` int(11) DEFAULT '0',
  `level_explore_count` varchar(1000) DEFAULT '',
  `can_date_count` int(11) DEFAULT '0' COMMENT '可以约会的总次数',
  `today_date_count` int(11) DEFAULT '0' COMMENT '今天已经约会的次数',
  `collect_gid` varchar(3000) DEFAULT '' COMMENT '剧情收集',
  `random_cd` int(11) DEFAULT '0' COMMENT '随机小剧情cd时间',
  `group_reward` varchar(1000) NOT NULL DEFAULT '' COMMENT '剧情收集奖励领取情况',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_gid` (`user_id`,`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `zombie_pet_explore_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `pet_gid` int(11) DEFAULT '0',
  `quality` int(11) DEFAULT '0',
  `explore_time` int(11) DEFAULT NULL,
  `explore_rewards` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `zombie_pet_hospital` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `fluid` int(11) DEFAULT NULL,
  `fluid_max` int(11) DEFAULT '0',
  `last_update_fluid_time` int(11) DEFAULT '0',
  `wounded_map` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `zombie_tech` (
  `user_id` bigint(20) NOT NULL,
  `techs` varchar(1000) DEFAULT NULL,
  `use_in_city_defence` int(11) NOT NULL DEFAULT '0',
  `story_step` varchar(1000) DEFAULT NULL,
  `gene` int(11) NULL DEFAULT 0 COMMENT '基因当前档次的gid',
  `gene_tutorial` int(11) NULL DEFAULT 0 COMMENT '引导进度,可以引导:1,完成引导/没有引导:0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_zombie_pet_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `operate_time` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `heal_type` int(11) DEFAULT '0',
  `intimacy_type` int(11) DEFAULT '0',
  `explore_type` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_zombie_solider_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `operate_time` bigint(20) NOT NULL DEFAULT '0',
  `recrut_count` int(11) DEFAULT '0',
  `fight_count` int(11) DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_endless_ordnance_shop` (
  `user_id` bigint(20) NOT NULL,
  `shop_items` varchar(255) NOT NULL DEFAULT '',
  `shop_item_nums` varchar(255) NOT NULL,
  `item_discount` varchar(255) NOT NULL DEFAULT '',
  `user_buy_items` varchar(1000) NOT NULL DEFAULT '',
  `refresh_index` int(11) NOT NULL DEFAULT '0',
  `last_reset_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_endless_ordnance_refresh_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `cost` int(11) DEFAULT NULL,
  `refresh_index` int(11) DEFAULT NULL,
  `refresh_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_endless_ordnance_buy_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `cost` int(11) DEFAULT NULL,
  `item_id` int(11) DEFAULT NULL,
  `buy_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `gs_ban_user` (
  `user_id` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_christmas_gift_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `last_gift_interval_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_battle_pass_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `score` bigint(20) DEFAULT '0',
  `buy_battle_pass` tinyint(4) DEFAULT '0',
  `finish` tinyint(4) DEFAULT '0',
  `finish_tier_reward` varchar(1000) DEFAULT NULL,
  `finish_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8;

CREATE TABLE `user_battle_pass_task` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `task_index` int(11) DEFAULT NULL,
  `target_count` bigint(20) DEFAULT '0',
  `refresh_time` bigint(20) unsigned NOT NULL,
  `finish` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`user_id`,`activity_id`,`task_index`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_battle_pass_buy_score_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `buy_score` int(11) DEFAULT '0',
  `buy_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_battle_pass_task_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `task_index` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `task_normal` (`task_index`,`activity_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_battle_pass_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` int(11) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `send_mail` tinyint(4) DEFAULT '0',
  `send_mail_time` int(11) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_user_presidentpackage` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_president_package` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `message` varchar(500) DEFAULT NULL,
  `chat_id` bigint(20) DEFAULT NULL,
  `package_gid` int(11) DEFAULT NULL,
  `package_level` int(11) DEFAULT NULL,
  `left_count` int(11) DEFAULT NULL,
  `data` MEDIUMTEXT DEFAULT NULL,
  `invalid` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `finish_time` (`finish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_recharge_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `recharge_count` int(11) DEFAULT NULL,
  `create_time` int(11) DEFAULT '0',
  `recharge_logs` varchar(5000) DEFAULT NULL,
  `reward_logs` varchar(5000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_alliance_recharge_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `reward_logs` varchar(500) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_mail_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `cate` int(11) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `mail_id` bigint(20) DEFAULT '0',
  `mail_type` int(11) DEFAULT '0',
  `reward` varchar(2000) DEFAULT NULL,
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `mail_id` (`mail_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_chris_tree_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT 0,
  `act_id` bigint(20) DEFAULT 0,
  `score` int(11) DEFAULT 0,
  `cur_score` int(11) DEFAULT 0,
  `have_buy_shop` varchar(1000) DEFAULT '',
  `ref_shop_time` int(11) DEFAULT 0,
  `have_buy_ex_shop` varchar(1000) DEFAULT '',
  `last_update_time_int` INT(11) NULL DEFAULT 0,
  `have_buy_ex_shops` VARCHAR(4096) NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_chris_tree_alli` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alli_id` bigint(20) DEFAULT NULL,
  `act_id` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `alli_act` (`alli_id`,`act_id`),
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_decorate_chris_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` int(11) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `send_mail_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`activity_id`),
  KEY `send_mail_time` (`send_mail_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_chris_tree_user_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `act_id` bigint(20) DEFAULT NULL,
  `start_time` int(11) DEFAULT 0,
  `score` int(11) DEFAULT 0,
  `use_type` int(11) DEFAULT 0,
  `cost_reward` longtext,  
  `reward` varchar(1000) DEFAULT '',
  `random_reward` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `act_id` (`act_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_alliance_upgrade_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `operate_time` bigint(20) NOT NULL DEFAULT '0',
  `allianc_id` bigint(20) NOT NULL DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `allianc_id` (`allianc_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_stage_task_new` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `task_id` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `cur_val` bigint(20) DEFAULT NULL,
  `guide` tinyint(1) DEFAULT NULL,
  `task_r` tinyint(1) DEFAULT NULL,
  `group_r` tinyint(1) DEFAULT NULL,
  `conf_version` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `task_id` (`task_id`) USING BTREE,
  KEY `group_id` (`group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_stage_task_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `init_state` int(11) DEFAULT NULL,
  `task_type` int(11) DEFAULT NULL,
  `record` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_stage_task_bk2` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `task_id` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `cur_val` bigint(20) DEFAULT NULL,
  `tar_val` bigint(20) DEFAULT NULL,
  `guide` tinyint(1) DEFAULT NULL,
  `task_r` tinyint(1) DEFAULT NULL,
  `group_r` tinyint(1) DEFAULT NULL,
  `conf_version` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_feed_box_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `level` int(11) DEFAULT '0',
  `xp` int(11) DEFAULT '0',
  `unlock_mojo_level` int(11) DEFAULT '0',
  `level_reward` varchar(2000) NOT NULL,
  `unlock_level_reward` varchar(2000) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_repeat_chat_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `md5` varchar(40) DEFAULT '',
  `def_text` longtext,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(10) NOT NULL DEFAULT '0',
  `create_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `md5` (`md5`),
  KEY `creat_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_mine_local_user` (
  `user_id` bigint(20) NOT NULL,
  `attack_count` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT '0',
  `refresh_time` bigint(20) DEFAULT NULL,
  `buy_count` int(11) DEFAULT NULL,
  `attack_time` bigint(20) DEFAULT NULL,
  `attack_uuid` varchar(100) DEFAULT NULL,
  `mine_node_id` bigint(20) DEFAULT NULL,
  `error_recover_count` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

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

CREATE TABLE `user_new_battle_pass_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `buy_battle_pass` tinyint(4) DEFAULT '0',
  `buy_time` int(11) DEFAULT '0',
  `finish` tinyint(4) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `notify_task_count` int(11) DEFAULT '-1',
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
  `common_reward_time` bigint(20) DEFAULT '0',
  `senior_reward_time` bigint(20) DEFAULT '0',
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

CREATE TABLE `mail_single_chat_audit` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `sender_info` varchar(1000) DEFAULT NULL,
  `receiver_info` varchar(1000) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `content_str` varchar(10000) DEFAULT NULL,
  `emoji` INT(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `message_audit_check_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `message_type` varchar(100) DEFAULT NULL,
  `message` varchar(10000) DEFAULT NULL,
  `check_type` varchar(100) DEFAULT NULL,
  `check_result` varchar(1000) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`),
  KEY `create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `user_login_app_name` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `login_channel` varchar(1200) DEFAULT '',
  `app_name` varchar(1200) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_power_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0' comment '含义和user_id相同',
  `date_id` int(11) DEFAULT '0' comment '日期数字,yyyyMMdd(例如 20200520)',
  `last_time` int(11) DEFAULT '0' comment '记录创建时间',
  `city_level` int(11) DEFAULT '0' comment '城市等级',
  `troop` bigint(20) DEFAULT '0' comment '部队战斗力',
  `building` bigint(20) DEFAULT '0' comment '建筑物战斗力',
  `academy_tech` bigint(20) DEFAULT '0' comment '科技战斗力',
  `defence` bigint(20) DEFAULT '0' comment 'aoz没有意义',
  `equip` bigint(20) DEFAULT '0' comment '装备战斗力',
  `pure` bigint(20) DEFAULT '0' comment '用户等级的战斗力',
  `pet` bigint(20) DEFAULT '0' comment '宠物战斗力，aoz没有意义',
  `badge` bigint(20) DEFAULT '0' comment '勋章战斗力',
  `hero` bigint(20) DEFAULT '0' comment '英雄战斗力',
  `zombie_gene`  bigint(20) NULL DEFAULT 0,
  `decorate` BIGINT(20) NULL DEFAULT 0,
  `fighter` bigint(20) DEFAULT 0 NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8 comment='玩家每天最后一次登录的战斗力记录';

CREATE TABLE `user_illegal_icon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `icon_id` bigint(20) DEFAULT NULL comment '上传图片id',
  `mojo` int(11) DEFAULT '0' comment '上传费用',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='用户上传图片的记录';

CREATE TABLE `mail_group_chat_audit` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL comment '邮件发送者的user_id',
  `sender` bigint(20) NOT NULL comment '邮件发送者的user_id',
  `receiver` bigint(20) NOT NULL comment '邮件接收者的user_id',
  `mail_type` int(5) NOT NULL comment '邮件类型，聊天类型有GroupChat和SingleChat两种',
  `send_time` int(10) DEFAULT '0' comment '本表中缓存的邮件尚未发送,此字段并未赋值',
  `title` bigint(20) DEFAULT '0' comment '邮件的title_id',
  `content` bigint(20) DEFAULT '0' comment 'mail_text表中的content_id',
  `reward` varchar(1000) DEFAULT NULL comment '邮件附带的奖励',
  `alliance_id` bigint(20) DEFAULT '0' comment '联盟id',
  `topic_id` varchar(20) DEFAULT NULL comment 'topic_id==0的为新开的聊天,否则为已有聊天邮件基础上的后续聊天',
  `alliance_short_name` varchar(45) DEFAULT NULL comment '联盟的缩写',
  `group_id` bigint(20) NOT NULL DEFAULT '0' comment 'group_id==0的为全联盟聊天,否则为群组聊天',
  `leave_user` bigint(20) NOT NULL DEFAULT '0' comment '继承自GroupChatMail,本表中未用到',
  `at_user_id` bigint(20) NOT NULL DEFAULT '0' comment '继承自GroupChatMail,本表中未用到',
  `create_user` bigint(20) NOT NULL DEFAULT '0' comment '继承自GroupChatMail,本表中未用到',
  `join_user` text NOT NULL comment '继承自GroupChatMail,本表中未用到',
  `members` text NOT NULL comment '群组聊天成员的user_id',
  `content_str` varchar(10000) DEFAULT NULL comment 'base64后的聊天内容',
  `emoji` INT(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 comment='多人聊天的未发送邮件记录';


CREATE TABLE `activity_accumulate_consume_state` (
  `activity_id` bigint(20) NOT NULL comment '活动ID',
  `start_send_mail_time` int(11) DEFAULT NULL comment '开始发送未领奖邮件时间',
  `finish_send_mail_time` int(11) DEFAULT NULL comment '结束发送未领奖邮件是一件',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='累计消费活动发送未领奖邮件记录';

CREATE TABLE `manual_audit_cache` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增且唯一',
  `user_id` bigint NOT NULL COMMENT '发送者的user_id',
  `audit_type` int NOT NULL COMMENT '类型,个人签名=1,联盟介绍=2,联盟日程=3',
  `send_time` int DEFAULT '0' COMMENT '本表中缓存的邮件尚未发送,此字段并未赋值',
  `content_str` varchar(10000) DEFAULT NULL COMMENT 'base64后的聊天内容',
  `blocked` tinyint(1) DEFAULT '0' COMMENT '是否被智滤宝拦截',
  `processed` tinyint(1) DEFAULT '0' COMMENT '该行是否已被人工审核处理',

  `language` int DEFAULT '0' COMMENT '联盟介绍的request_language',
  `announcement` varchar(10000) DEFAULT NULL COMMENT '联盟介绍的request_announcement',
  `name` varchar(1000) DEFAULT NULL COMMENT '联盟介绍的request_name',
  `short_name` varchar(45) DEFAULT NULL COMMENT '联盟介绍的request_short_name',
  `need_verify` tinyint(1) DEFAULT '0' COMMENT '联盟介绍的request_need_verify',
  `min_power` bigint DEFAULT '0' COMMENT '联盟介绍的request_min_power',
  `min_user_level` int DEFAULT '0' COMMENT '联盟介绍的request_min_user_level',
  `min_city_level` int DEFAULT '0' COMMENT '联盟介绍的request_min_city_level',

  `request_id` bigint DEFAULT '0' COMMENT '联盟日程的request_id',
  `agenda_type` int DEFAULT '0' COMMENT '新建=0,更新=1',
  `title` varchar(150) DEFAULT '0' COMMENT '联盟日程的title',
  `request_time` int DEFAULT '0' COMMENT '联盟日程的request_id',
  `need_offline_msg` tinyint(1) DEFAULT '0' COMMENT '联盟介绍的request_need_offline_msg',
  `alliance_id` bigint DEFAULT '0' COMMENT '联盟id',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='个人签名/联盟宣言/联盟日程的人工审核缓存';

CREATE TABLE `mail_audit_failed` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `sender` bigint NOT NULL,
  `receiver` bigint NOT NULL,
  `mail_type` int NOT NULL,
  `send_time` int NOT NULL,
  `title` bigint NOT NULL DEFAULT '0',
  `content` bigint NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `audit_type` int DEFAULT '0' COMMENT'审核类型,个人签名=1,联盟宣言=2,联盟日程=3',
  `content_str` varchar(1000) DEFAULT NULL COMMENT '被审核的内容',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核不通过后发邮件告知玩家';

CREATE TABLE `payment_package_free_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL ,
  `payment_channel` varchar(45) DEFAULT NULL comment '礼包对应的渠道号',  
  `mojo` int(11) DEFAULT NULL comment '钻石',
  `create_time` bigint(20) DEFAULT NULL comment '创建时间',
  `package_activity` bigint(20) DEFAULT NULL comment '礼包对应的活动id',
  `package_rewards` varchar(1000) DEFAULT NULL comment '礼包包含的奖励道具列表',
  `gid` int(11) DEFAULT NULL comment '礼包gid',
  `server_id` int(11) DEFAULT '0' comment '服务器id',
  `item_mojo` int(11) DEFAULT '0' comment '礼包道具的mojo价值',
  `package_type` int(11) DEFAULT '0' comment '礼包配置里面的礼包类型',  
  `city_level` int(11) DEFAULT '0' comment '支付时候的成功等级',
  `user_level` int(11) DEFAULT '0' comment '支付时候的玩家等级',
  `act_name` varchar(500) DEFAULT NULL comment '活动名称',
  `ip` varchar(500) DEFAULT NULL comment '支付时候的IP', 
  `device_id` varchar(500) DEFAULT NULL comment '支付时候的设备id',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`,`package_activity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='免费礼包的领取记录';

CREATE TABLE `user_antibot_captcha` (
  `user_id` bigint(20) NOT NULL,
  `captcha_token` varchar(100) DEFAULT NULL comment '当前生成的验证码',
  `last_captcha_time` bigint(20) DEFAULT NULL comment '验证码生成时间',
  `count` int(11) DEFAULT NULL comment '当天生成验证码的次数',
  `refresh_time` bigint(20) DEFAULT NULL comment '刷新验证码次数的时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='反机器人的验证码数据表';

CREATE TABLE `user_antibot_captcha_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `user_name` varchar(100) DEFAULT NULL comment '玩家名字',
  `event_name` varchar(100) DEFAULT NULL comment '相关事件的名字. createToken: 触发验证码; checkSuccess: 验证成功; checkFail: 验证失败; refresh: 刷新验证码; kickout: 服务器将玩家踢出',
  `event_time` bigint(20) DEFAULT '0' comment '事件发生事件',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `event_time` (`event_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='反机器人验证码日志';

CREATE TABLE `mail_bind_email` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `value1` varchar(2000) DEFAULT '' comment '1表示提醒邮件, 2表示绑定成功带奖励邮件',
  `value2` varchar(2000) DEFAULT '' comment '邮件地址',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='绑定相关的邮件';

CREATE TABLE `user_bind_email` (
  `user_id` bigint(20) NOT NULL,
  `remind_time` bigint(20) DEFAULT NULL comment '最近一次提醒绑定的时间',
  `active_time` bigint(20) DEFAULT NULL comment '发送绑定邮件的时间',
  `frozen_time` bigint(20) NOT NULL DEFAULT '0' comment '发送解绑邮件的时间',
  `reward_time` bigint(20) NOT NULL DEFAULT '0' comment '领取绑定奖励时间',
  `email_addr` varchar(200) DEFAULT '' comment '绑定成功的邮箱',
  `active_email_addr` varchar(200) DEFAULT '' comment '正在绑定过程中的邮箱',
  PRIMARY KEY (`user_id`),
  KEY `email_addr_idx` (`email_addr`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='玩家绑定邮箱相关信息';

CREATE TABLE `forbid_war_chat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `war_type` int(11) DEFAULT NULL,
  `war_status` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=191 DEFAULT CHARSET=utf8;

CREATE TABLE `mail_expedition_war` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `war_cate` int(11) NOT NULL DEFAULT '0' comment '远征邮件不同类型',
  `war_type` int(11) NOT NULL DEFAULT '0' comment '初赛决赛半决赛',
  `war_id` bigint(20) NOT NULL DEFAULT '0' comment 'warid',
  `season_idx` bigint(20) NOT NULL DEFAULT '0' comment '赛季',
  `loop_idx` bigint(20) NOT NULL DEFAULT '0' comment '第几轮',
  `battle_idx` bigint(20) NOT NULL DEFAULT '0' comment '第几场战斗',
  `value1` varchar(2000) DEFAULT NULL comment '不同类型远征邮件描述',
  `value2` varchar(2000) DEFAULT NULL comment '不同类型远征邮件描述',
  `value3` varchar(2000) DEFAULT NULL comment '不同类型远征邮件描述',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `kingdom_info_expedition` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `king_id` bigint(20) NOT NULL comment '国王id',
  `king_time` int(11) DEFAULT '0' comment '国王任命时间',
  PRIMARY KEY (`id`),
  KEY `king_id` (`king_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_retention_info` (
  `user_id` bigint(20) NOT NULL,
  `day1` tinyint(4) DEFAULT '0' comment '次日登录标识是否发给客户端',
  `day7` tinyint(4) DEFAULT '0' comment '7日登录标识是否发给客户端',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='玩家留存标志位';

CREATE TABLE `user_cumulative_login_act`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '所属玩家ID',
  `activity_id` bigint(20) UNSIGNED NOT NULL COMMENT '活动ID',
  `enter_time` bigint(20) UNSIGNED NOT NULL COMMENT '第一次参与活动时间',
  `login_time` int(11) NOT NULL COMMENT '登录时间，单位：秒',
  `cumulative_days` int(11) NOT NULL DEFAULT 1 COMMENT '累积登录的天数',
  `reward_state` int(11) NOT NULL DEFAULT 1 COMMENT '玩家奖励状态：可领取=1，已经领取=0',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_uid_actId` (`user_id` ASC, `activity_id` ASC)
) ENGINE = InnoDB DEFAULT CHARACTER SET = utf8 COMMENT = '用户累积登录活动记录表';

CREATE TABLE `rank_board_daily_reward` (
  `user_id` bigint NOT NULL COMMENT '用户id,主键',
  `last_star_reward_time` bigint DEFAULT '0' COMMENT '最近一次领取星球榜奖励的时间戳',
  `last_world_reward_time` bigint DEFAULT '0' COMMENT '最近一次领取本服榜奖励的时间戳',
  `star_reward_status` tinyint DEFAULT '0' COMMENT '是否能领取星球榜奖励,true:可以 false：不可以',
  `world_reward_status` tinyint DEFAULT '0' COMMENT '是否能领取本服榜奖励,true:可以 false：不可以',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB CHARSET=utf8;

CREATE TABLE `automatic_kill_monster` (
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `min_level` int(10) DEFAULT '0' COMMENT '打怪的最小等级，以0起始',
  `max_level` int(10) DEFAULT '0' COMMENT '打怪的最大等级，以0起始',
  `max_queue` int(10) DEFAULT '0' COMMENT '打怪最大队列数',
  `time_limit_in_minute` int(11) DEFAULT '0' COMMENT '最大行军距离，单位是分钟，0表示无限制',
  `soliders1` varchar(1000) DEFAULT '' COMMENT '第一队列的部队数据',
  `soliders2` varchar(1000) DEFAULT '' COMMENT '第二队列的部队数据',
  `soliders3` varchar(1000) DEFAULT '' COMMENT '第三队列的部队数据',
  `soliders4` varchar(1000) DEFAULT '' COMMENT '第四队列的部队数据',
  `soliders5` varchar(1000) DEFAULT '' COMMENT '第五队列的部队数据',
  `fighter_ids` varchar(100) DEFAULT '' NULL,
  `end_time` int(10) DEFAULT '0' COMMENT '打怪结束的时间戳',
  `items` varchar(1000) DEFAULT '' COMMENT '打怪行军的相关道具',
  `click_count` int(10) DEFAULT '0' COMMENT '打怪次数',
  `auto_state` int(10) DEFAULT '0' COMMENT '打怪状态，共18种，详见AutomaticKillMonsterEnum',
  `click_times` int(10) DEFAULT '0' COMMENT '打怪状态的时间戳',
  `total_time` int(10) DEFAULT '0' COMMENT '最近一趟打怪使用的时间',
  `used_items` varchar(1000) DEFAULT '' COMMENT '本次使用的打怪行军的相关道具',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `automatic_kill_monster_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `auto_state` int(10) NOT NULL DEFAULT '0' COMMENT '打怪状态，共18种，详见AutomaticKillMonsterEnum',
  `battle_time` int(10) NOT NULL DEFAULT '0' COMMENT '一趟打怪的开始时间',
  `monster_lv` int(10) NOT NULL DEFAULT '0' COMMENT '怪的等级，以0起始',
  `ext_state` INT(10) DEFAULT 0 NOT NULL,
  `ext_log` VARCHAR(200) NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `automatic_kill_monster_log_gmt` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `auto_state` int(10) NOT NULL DEFAULT '0' COMMENT '打怪状态，共18种，详见AutomaticKillMonsterEnum',
  `battle_time` int(10) NOT NULL DEFAULT '0' COMMENT '一趟打怪的开始时间',
  `monster_lv` int(10) NOT NULL DEFAULT '0' COMMENT '怪的等级，以0起始',
  `ext_state` INT(10) DEFAULT 0 NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_war_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL COMMENT '活动id',
  `enter_time` bigint(20) unsigned NOT NULL COMMENT '创建时间',
  `weapon_level` int(11) DEFAULT NULL COMMENT '武器等级',
  `weapon_exp` int(11) DEFAULT NULL COMMENT '武器经验',
  `best_score` int(11) DEFAULT NULL COMMENT '活动最好成绩',
  `today_best_score` int(11) DEFAULT NULL COMMENT '活动当天最好成绩',
  `fight_count` int(11) DEFAULT NULL COMMENT '玩家当天的战斗次数',
  `buy_count` int(11) DEFAULT NULL COMMENT '玩家当天的购买次数',
  `refresh_time` bigint(20) DEFAULT NULL COMMENT '刷新每天数据的时间',
  `daily_reward_time` bigint(20) DEFAULT NULL COMMENT '每天最好成绩邮件时间，固定为第二天的0点',
  `final_reward_time` bigint(20) DEFAULT NULL COMMENT '发送最终奖励的时间',
  `secret_key` varchar(100) DEFAULT NULL COMMENT '战斗之前生成的加密密钥',
  `best_score_time` bigint(20) DEFAULT NULL COMMENT '活动最好成绩的生成时间',
  `enter_city_level` int(11) DEFAULT NULL COMMENT '参加活动时候的城市等级',
  `refund` tinyint(4) DEFAULT '0' COMMENT '是否根据上次活动的巨炮等级做了回收',
  `refund_count` int(11) DEFAULT '0' COMMENT '回收的巨炮原件数量',
  `cur_stage` int(11) DEFAULT NULL COMMENT '当前数据对于的战斗的怪物难度，1：血腥尸潮，2：至暗时刻',
  `level_reward` VARCHAR(100) NULL COMMENT '已领取的巨炮等级奖励',
  `level_reward_time` BIGINT(20) DEFAULT 0 NULL COMMENT '巨炮等级奖励领取完毕的时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_war_activity_battlelog` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL COMMENT '活动id',
  `score` int(11) DEFAULT NULL COMMENT '玩家积分',
  `create_time` bigint(20) DEFAULT NULL COMMENT '战斗生成时间',
  `summary` varchar(5000) DEFAULT NULL COMMENT '客户端传过来的战斗相关数据',
  `free_fight` tinyint(4) DEFAULT NULL COMMENT '是否是免费的战斗',
  `cost_time` float DEFAULT NULL COMMENT '战斗持续时间，单位是秒',
  `cur_stage` int(11) DEFAULT NULL COMMENT '当前战斗对应的难度级别，1：血腥尸潮，2：至暗时刻',
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`,`activity_id`),
  KEY `create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_incity_war_activity_daily_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT '0' COMMENT '玩家积分',
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  `reward_time` bigint(20) NOT NULL COMMENT '获取奖励的时间，第二天的0点',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_incity_war_state` (
  `activity_id` bigint(20) NOT NULL,
  `daily_score_reward_time` bigint(20) DEFAULT NULL COMMENT '已经结算的每天奖励的时间，固定是服务器时间0点',
  `final_rank_time` bigint(20) DEFAULT NULL COMMENT '发送最终奖励的时间',
  `level_reward_time` BIGINT(20) DEFAULT 0 NULL COMMENT '补发巨炮等级奖励',
  `top10_mail_time` BIGINT(20) DEFAULT 0 NULL COMMENT 'top10邮件',
  `group_id` int(11) DEFAULT NULL COMMENT '本服务器在跨服排名中的分组',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_incity_war_activity_final_rank` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT '0' COMMENT '玩家积分',
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  `user_rank` int(11) NOT NULL COMMENT '玩家排名',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_war_activity_battledata` (
  `user_id` bigint(20) NOT NULL,
  `max_point` int(11) DEFAULT NULL COMMENT '战斗最高积分',
  `data` mediumtext COMMENT '怪物的数据，格式是-10000,time,gid,count,area,gid,count,area,....,-10000,time,gid,count,area....',
  `data_checksum` varchar(200) DEFAULT NULL COMMENT 'data字符串对应的checksum,使用sha256计算',  
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_agenda_title_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` mediumtext CHARACTER SET utf8,
  `zh_TW` mediumtext CHARACTER SET utf8,
  `en_US` mediumtext CHARACTER SET utf8,
  `zh_HK` mediumtext CHARACTER SET utf8,
  `jp_JP` mediumtext,
  `ko_KR` mediumtext,
  `default_lan` tinyint(4) DEFAULT '0' COMMENT '默认语言',
  `de` mediumtext,
  `ar` mediumtext,
  `nl` mediumtext,
  `fr` mediumtext,
  `es` mediumtext,
  `pt` mediumtext,
  `ru` mediumtext,
  `indo` mediumtext,
  `th` mediumtext,
  `VN` mediumtext,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

CREATE TABLE `alliance_agenda_comment_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` mediumtext CHARACTER SET utf8,
  `zh_TW` mediumtext CHARACTER SET utf8,
  `en_US` mediumtext CHARACTER SET utf8,
  `zh_HK` mediumtext CHARACTER SET utf8,
  `jp_JP` mediumtext,
  `ko_KR` mediumtext,
  `default_lan` tinyint(4) DEFAULT '0' COMMENT '默认语言',
  `de` mediumtext,
  `ar` mediumtext,
  `nl` mediumtext,
  `fr` mediumtext,
  `es` mediumtext,
  `pt` mediumtext,
  `ru` mediumtext,
  `indo` mediumtext,
  `th` mediumtext,
  `VN` mediumtext,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;


CREATE TABLE `activity_accumulate_payment_state` (
  `activity_id` bigint(20) NOT NULL comment '活动ID',
  `start_send_mail_time` int(11) DEFAULT NULL comment '开始发送未领奖邮件时间',
  `finish_send_mail_time` int(11) DEFAULT NULL comment '结束发送未领奖邮件是一件',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='累计充值活动发送未领奖邮件记录';

CREATE TABLE `payment_refund` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增ID',
  `user_id` bigint(20) DEFAULT NULL COMMENT '退款的uid(游戏服)',
  `source_order_id` varchar(1000) DEFAULT '' COMMENT '退款订单(第三方平台)',
  `refund_time` bigint(20) DEFAULT NULL COMMENT '退款时间',
  `gid` int(11) DEFAULT '0' COMMENT '扣除物品gid',
  `lvl` int(11) DEFAULT '0' COMMENT '扣除物品lvl',
  `old_cnt` bigint(20) DEFAULT '0' COMMENT '扣除之前的数量',
  `new_cnt` bigint(20) DEFAULT '0' COMMENT '扣除之后的数量',
  `need_sub_cnt` bigint(20) DEFAULT '0' COMMENT '需要扣除的数量',
  `real_sub_cnt` bigint(20) DEFAULT '0' COMMENT '实际扣除的数量=old_cnt-new_cnt',
  `create_time` bigint(20) DEFAULT '0' COMMENT '游戏服扣除订单奖励时间',
  `currency_ammount` float DEFAULT '0' COMMENT '订单金额',
  `extra_mojo` bigint(20) DEFAULT '0',
  `extra_free_mojo` bigint(20) DEFAULT '0',
  `extra_food` bigint(20) DEFAULT '0',
  `extra_oil` bigint(20) DEFAULT '0',
  `extra_iron` bigint(20) DEFAULT '0',
  `extra_rareearth` bigint(20) DEFAULT '0',
  `payment_channel` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8;

CREATE TABLE `mail_incity_war_activity_refund` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_war_core_chip`  (
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '用户id',
  `level` int(11) NULL DEFAULT 0 COMMENT '核心等级',
  `exp` int(255) NULL DEFAULT 0 COMMENT '经验值',
  `point` int(11) NULL DEFAULT 0 COMMENT '强化点数',
  `upgrade_cost_sum` bigint(20) NULL DEFAULT 0 COMMENT '用户终生消耗原件数',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '核心芯片' ;

CREATE TABLE `user_incity_war_enhance_chip`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '用户id',
  `gid` int(11) NOT NULL COMMENT '强化芯片gid',
  `level` int(11) NULL DEFAULT 0 COMMENT '强化芯片等级，-1：尚未激活，0：激活，>0:当前等级',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_uid_gid`(`user_id`, `gid`) USING BTREE COMMENT 'uid索引'
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '强化芯片';

CREATE TABLE `operation_daily_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0' comment  '玩家id',
  `uid` bigint(20) NOT NULL DEFAULT '0' comment  '玩家id',
  `date_id` int(11) DEFAULT '0' comment  '时间',
  `ind` int(11) DEFAULT '0' comment  'index',
  `target_count` int(11) DEFAULT '0' comment  '目标数量',
  `finish_times` int(11) DEFAULT '0' comment  '完成数量',
  `score` int(11) DEFAULT '0' comment  '积分',
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `operation_daily_task_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0' comment  '玩家id',
  `uid` bigint(20) NOT NULL DEFAULT '0' comment  '玩家id',
  `date_id` int(11) DEFAULT '0' comment  '时间自然日',
  `index_list` varchar(1000) DEFAULT '' comment  '已领取奖励索引',
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_buff` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL COMMENT '联盟id',
  `gid` int(11) DEFAULT NULL COMMENT 'buff的gid',
  `level` int(11) DEFAULT NULL,
  `expire_time` bigint(20) DEFAULT NULL COMMENT 'buff结束时间，单位是毫秒',
  `default_skin` tinyint(4) DEFAULT NULL COMMENT '是否是当前生效的皮肤',
  PRIMARY KEY (`id`),
  UNIQUE KEY `alliance` (`alliance_id`,`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

create table `user_alliance_treasure` (
`id` bigint unsigned NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0' COMMENT '玩家id',
`activity_id` bigint unsigned NOT NULL COMMENT '活动id',
`enter_time` bigint unsigned NOT NULL COMMENT '创建时间',
`bound_alliance_id` bigint DEFAULT '0' COMMENT '玩家绑定的联盟id',
`bound_status` int DEFAULT '0' COMMENT '玩家的绑定状态 0：已正常绑定联盟 1：已有联盟但人数已满 2：未加入联盟且未绑定联盟 3：已绑定联盟，但身处非绑定的其他盟中',
`mojo_total` bigint DEFAULT '0' COMMENT '玩家购买的总黄金',
`mojo_alliance` bigint DEFAULT '0' COMMENT '绑定联盟后购买的黄金',
`amount` float DEFAULT '0' COMMENT '玩家的付费量',
`thumb_number` int DEFAULT '0' COMMENT '主键的user_id被点赞数',
`quest_score` int NOT NULL DEFAULT '0' COMMENT '通过完成每日任务获得的联盟积分贡献',
`quest_1_process` int NOT NULL DEFAULT '0' COMMENT '完成任务1的次数',
`quest_1_reward_status` int DEFAULT '0' COMMENT '领取任务1奖励的状态, 0：未完成不可领 1:可以领取 2：已领取',
`quest_2_process` int NOT NULL DEFAULT '0' COMMENT '完成任务2的次数',
`quest_2_reward_status` int DEFAULT '0' COMMENT '领取任务2奖励的状态, 0：未完成不可领 1:可以领取 2：已领取',
`latest_quest_time` int NOT NULL DEFAULT '0' COMMENT '最近一次完成每日任务的时间戳,单位是秒',
`personal_reward_level` int DEFAULT '0' COMMENT '当前所达到的个人奖励的等级',
`alliance_reward_level` int DEFAULT '0' COMMENT '当前所达到的联盟奖励的等级',
`personal_reward_status` varchar(100) DEFAULT '0' COMMENT '领取个人奖励的状态,0：未完成不可领 1:可以领取 2：已领取',
`alliance_reward_status` varchar(100) DEFAULT '0' COMMENT '是否已领取该等级的联盟奖励,0：未完成不可领 1:可以领取 2：已领取',
`first_appear` tinyint NOT NULL DEFAULT '1' COMMENT '是否第一次点进主界面',
`finish_new_tips` varchar(100) DEFAULT NULL,
PRIMARY KEY (`id`),
UNIQUE KEY `user_activity` (`user_id`,`activity_id`),
KEY `activity_id` (`activity_id`),
KEY `bound_alliance_id` (`bound_alliance_id`)
) DEFAULT CHARSET=utf8;

create table `alliance_treasure_info` (
`id` bigint unsigned NOT NULL AUTO_INCREMENT,
`alliance_id` bigint NOT NULL DEFAULT '0' COMMENT '联盟id',
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`create_time` bigint NOT NULL DEFAULT '0' COMMENT '联盟寻宝的开始时间戳',
`bound_total_members` int DEFAULT '0' COMMENT '绑定的总玩家数',
`bound_mojo_members` int DEFAULT '0' COMMENT '绑定的付费玩家数',
`basic_score` bigint DEFAULT '0' COMMENT '联盟基础积分',
`total_score` bigint DEFAULT '0' COMMENT '联盟总积分',
`total_amount` float DEFAULT '0' COMMENT '总付费量',
`quest_1` int DEFAULT '0' COMMENT '任务1完成人数',
`quest_2` int DEFAULT '0' COMMENT '任务2完成人数',
`max_members` int DEFAULT '0' COMMENT '联盟人数上限,活动绑定的人数上限等于联盟人数上限',
`treasure_level` int DEFAULT '0' COMMENT '联盟寻宝的等级',
`buff_reward_time` int(11) DEFAULT '0',
PRIMARY KEY(`id`),
UNIQUE KEY `alliance_activity` (`alliance_id`, `activity_id`),
KEY `activity_id` (`activity_id`)
) DEFAULT CHARSET=utf8;

create table `alliance_treasure_thumb` (
`id` bigint unsigned NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0' COMMENT '玩家id',
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`thumb_user_id` bigint NOT NULL DEFAULT '0' COMMENT '被点赞的玩家id',
`last_thumb_time` bigint DEFAULT '0' COMMENT '被点赞的玩家id最近一次被点赞的时间戳',
`thumb_number` int DEFAULT '0' COMMENT '主键的user_id被点赞数',
PRIMARY KEY(`id`),
UNIQUE KEY `combination` (`user_id`, `thumb_user_id`, `activity_id`) COMMENT '一次活动中，玩家只能给每个玩家每天点赞一次',
KEY (`activity_id`)
) DEFAULT CHARSET=utf8;

create table `alliance_treasure_user_mojo_log` (
`id` bigint unsigned NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0' COMMENT '玩家id',
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`alliance_id` bigint NOT NULL DEFAULT '0' COMMENT '联盟id',
`mojo` bigint NOT NULL DEFAULT '0' COMMENT '购买的黄金数',
`payment_id` bigint NOT NULL DEFAULT '0' COMMENT 'payment_order表中的id',
`payment_time` bigint NOT NULL COMMENT '订单支付时间',
`order_id` varchar(50) NOT NULL DEFAULT '' COMMENT 'payment_order表中的order_id',
PRIMARY KEY(`id`),
KEY `user_id` (`user_id`),
KEY `alliance_id`  (`alliance_id`),
KEY `activity_id` (`activity_id`)
) DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_treasure_activity_reward` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `reward_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '奖励发放时间',
  `title_str` varchar(1000) DEFAULT '' COMMENT '邮件的标题字符串',
  `content_str` varchar(1000) DEFAULT '' COMMENT '邮件的内容字符串',
  `alli_name` varchar(100) DEFAULT '' COMMENT '联盟名',
  `alli_short_name` varchar(20) DEFAULT '' COMMENT '联盟缩写',
  `reward_level_gold` bigint(20) DEFAULT '0' COMMENT '未领取的个人奖励档位的黄金数',
  `milestone_level` int(11) DEFAULT '0' COMMENT '未领取的联盟奖励的档位',
  `hall_boost_gid` int(11) DEFAULT '0' COMMENT '联盟主城buff的gid',
  `flag_boost_gid` int(11) DEFAULT '0' COMMENT '联盟旗帜buff的gid',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

create table `alliance_treasure_event_status` (
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`begin_time` int NOT NULL DEFAULT '0' COMMENT '活动的开始时间戳，单位秒',
`end_time` int NOT NULL DEFAULT '0' COMMENT '活动的结束时间戳，单位秒',
`preview_mail_status` tinyint NOT NULL DEFAULT '0' COMMENT '预告邮件的发送情况，0=未发送或活动已过期，1=已发送',
`day_1_reward_status` tinyint NOT NULL DEFAULT '0' COMMENT '第一天的发放情况，0=未发放，1=已发放',
`day_2_reward_status` tinyint NOT NULL DEFAULT '0' COMMENT '第二天的发放情况，0=未发放，1=已发放',
`final_reward_status` tinyint NOT NULL DEFAULT '0' COMMENT '结束后未领奖励的发放情况，0=未发放，1=已发放',
PRIMARY KEY(`activity_id`)
) DEFAULT CHARSET=utf8;


CREATE TABLE `dungeon_explorer_activity_state`  (
  `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
  `start_time` bigint(20) NULL DEFAULT NULL COMMENT '开始时间',
  `finished` int(11) NOT NULL DEFAULT 0 COMMENT '是否完成，1：完成',
  `data` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '扩展数据',
  `period` int(11) NULL DEFAULT 0 COMMENT '程序用:期数',
  PRIMARY KEY (`activity_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索活动状态数据表';


CREATE TABLE `mail_dungeon_explorer_rank_reward`  (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT 0,
  `content` bigint(20) NOT NULL DEFAULT 0,
  `reward` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `send_time` bigint(20) NULL DEFAULT NULL,
  `score` bigint(20) NULL DEFAULT 0 COMMENT '玩家积分',
  `activity_id` bigint(20) NULL DEFAULT 0 COMMENT '活动id',
  `user_rank` int(11) NOT NULL COMMENT '玩家排名',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id_normal`(`user_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索排行奖励邮件';

CREATE TABLE `operation_attack_dungeon_item_stat`  (
  `id` bigint(20) NOT NULL COMMENT '活动场次',
  `lv1_count` int(11) NULL DEFAULT 0 COMMENT '等级1道具使用数',
  `lv2_count` int(11) NULL DEFAULT 0 COMMENT '等级2道具使用数',
  `lv3_count` int(11) NULL DEFAULT 0 COMMENT '等级3道具使用数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢攻击增益道具使用统计日志';


CREATE TABLE `operation_hp_dungeon_item_stat`  (
  `id` bigint(20) NOT NULL COMMENT '活动场次',
  `lv1_count` int(11) NULL DEFAULT 0 COMMENT '等级1道具使用数',
  `lv2_count` int(11) NULL DEFAULT 0 COMMENT '等级2道具使用数',
  `lv3_count` int(11) NULL DEFAULT 0 COMMENT '等级3道具使用数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢血量增益道具使用统计日志';

CREATE TABLE `user_dungeon_explorer_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) unsigned NOT NULL COMMENT '所属玩家ID',
  `activity_id` bigint(20) unsigned NOT NULL COMMENT '活动ID',
  `enter_time` bigint(20) unsigned NOT NULL COMMENT '第一次参与活动时间',
  `main_city_level` int(11) NOT NULL COMMENT '玩家参加活动时的主堡等级',
  `period` int(11) NOT NULL COMMENT '活动期数，用来记录上次的排行数据',
  `part_num` int(11) NOT NULL DEFAULT '0' COMMENT '零件个数，依赖此内容产生排行',
  `layers` int(11) NOT NULL DEFAULT '1' COMMENT '当前地牢层数',
  `items` varchar(1024) DEFAULT '' COMMENT '当前玩家获得的道具列表',
  `cur_buffs` varchar(2048) DEFAULT NULL COMMENT '玩家当层的buff效果值',
  `buffs` varchar(2048) DEFAULT NULL COMMENT '玩家buffIds',
  `can_enter_next_layer` int(11) DEFAULT '0' COMMENT '是否可以进入下一层：默认为0：不可以，1：可以',
  `life_extension` int(4) NOT NULL DEFAULT '1' COMMENT '是否续命：默认为0:无需续命，1：需要弹出续命，2：已经续过命，不能再续命',
  `use_mojo_cnt` int(11) DEFAULT '0' COMMENT '使用黄金开箱子的次数，活动清空',
  `all_open_status` int(11) NOT NULL DEFAULT '0' COMMENT '所有格子全开的状态',
  `clear_status` int(11) NOT NULL DEFAULT '0' COMMENT '可否扫荡,0:可以,1:完成了扫荡',
  `update_part_num_timestamp` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新碎片数目的时间戳',
  `cure_times` int(11) NOT NULL DEFAULT '0' COMMENT '已经完成的治疗次数',
  `fight_final_boss_times` int(11) NOT NULL DEFAULT '0' COMMENT '战斗最终boss的次数',
  `is_send_un_used_item` INT(11) NULL DEFAULT 0 COMMENT '是否领取未耗尽道具',
  `attack_zombie_monster_score` INT(11) NULL DEFAULT 0,
  `attack_zombie_monster_max_score` INT(11) NULL DEFAULT 0,
  `attack_zombie_monster_score_update_time_int` INT(11) NULL DEFAULT 0,
  `attack_zombie_monster_max_score_update_time_int` INT(11) NULL DEFAULT 0,
  `max_layer`  INT(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `idx_uid_actId,period` (`user_id`,`activity_id`,`period`) USING BTREE COMMENT 'uid'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户地牢探索活动数据表';

CREATE TABLE `user_dungeon_explorer_army` (
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `soldier_map` varchar(1000) DEFAULT NULL COMMENT '编队数据,格式：gid,count,gid,count',
  `wounded_map` varchar(1000) DEFAULT NULL COMMENT '伤兵数据，格式：gid，count，gid，count',
  `saved_soldier_map` varchar(1000) DEFAULT NULL COMMENT '回兵基础值数据，格式：gid，count，gid，count',
  `titan_battle_info` varchar(1000) DEFAULT NULL COMMENT '泰坦战斗参与信息',
  `fighter_id` bigint(20) DEFAULT 0 NULL,
  `fighter_tech` varchar(2000) NULL,
  `fighter_battle_info` varchar(2000) NULL,
  `is_have_zombie_soldier` INT(11) NULL DEFAULT 0,
  `fighter_advance_level` INT(11) DEFAULT -1 NULL,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='地牢探索玩家编队数据表';

CREATE TABLE `user_dungeon_explorer_battle_report` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) unsigned NOT NULL COMMENT '所属玩家ID',
  `win` int(11) unsigned NOT NULL COMMENT '是否胜利',
  `act_id` bigint(20) NOT NULL COMMENT '活动ID',
  `period` int(11) NOT NULL COMMENT '活动期数',
  `layer` int(11) NOT NULL DEFAULT '1' COMMENT '当前地牢层数',
  `happen_time` int(11) unsigned NOT NULL COMMENT '参与时间',
  `soldier_pop` int(11) DEFAULT '0' COMMENT '士兵数目',
  `soldier_power` int(11) NOT NULL DEFAULT '0' COMMENT '士兵战力',
  `lose_power` int(11) NOT NULL COMMENT '损失战力\r\n',
  `lose_soldier_pop` int(11) NOT NULL DEFAULT '0' COMMENT '损失士兵',
  `wounded_pop` int(11) NOT NULL DEFAULT '0' COMMENT '伤兵数',
  `kill_enemy_pop` int(11) NOT NULL COMMENT '杀敌数',
  `rewards` varchar(1024) DEFAULT '' COMMENT '当前玩家获得的道具列表',
  `play_back_id` bigint(20) DEFAULT '0' COMMENT '录像id',
  `monster_id` int(11) DEFAULT NULL COMMENT '怪物ID',
  `monster_level` int(11) DEFAULT NULL COMMENT '怪物等级',
  `type` int(11) DEFAULT NULL COMMENT '战报类型',
  `final_boss_damage` bigint(20) DEFAULT '0' COMMENT '最终boss伤害值',
  `attack_cell_type` int(11) NULL DEFAULT 0 COMMENT '攻击格子的类型',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_uid_actId_period` (`user_id`,`act_id`,`period`) USING BTREE COMMENT 'uid'
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_dungeon_explorer_item_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户Id',
  `gid` int(11) NULL DEFAULT NULL COMMENT 'gid',
  `level` int(11) NULL DEFAULT NULL COMMENT 'level',
  `count` int(11) NULL DEFAULT NULL COMMENT 'count',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 default CHARACTER SET = utf8 COMMENT = '本次活动地牢获取的游戏内道具记录';


CREATE TABLE `user_dungeon_explorer_layer`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `layer_data` varchar(4096) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '地牢数据,数据组成：id(y*length+x),floorid,type,gid,level,cnt,otherinfos(依赖type数据格式不同),state,id(y*length+x),floorid,type,gid,level,cnt,otherinfors,state',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索玩家每层数据分布表';

CREATE TABLE `dungeon_explorer_global_score`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) NULL DEFAULT NULL COMMENT '活动id',
  `group_id` int(11) NULL DEFAULT NULL COMMENT '分组id',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `server_id` bigint(20) NULL DEFAULT NULL COMMENT '服务器id',
  `score` bigint(20) NULL DEFAULT NULL COMMENT '零件数，排行分数',
  `alliance_id` bigint(20) NULL DEFAULT NULL COMMENT '玩家联盟id',
  `alliance_short_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '玩家联盟简称',
  `add_time` bigint(20) NULL DEFAULT NULL COMMENT '最后增长时间',
  `period` int(11) NULL DEFAULT NULL COMMENT '当前地牢期数',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_activity_period`(`user_id`, `activity_id`, `period`) USING BTREE,
  INDEX `score`(`period`, `group_id`, `score`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARACTER SET = utf8  COMMENT = '地牢跨服排行榜' ;

CREATE TABLE `zombie_pet_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `pet_gid` int(11) DEFAULT '0',
  `state` int(11) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `finish_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`gid`,`pet_gid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_daily_big_boss_time` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `owner_id` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`) USING BTREE,
  KEY `start_time` (`start_time`) USING BTREE,
  KEY `end_time` (`end_time`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_daily_big_boss_alli` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` BIGINT(20) NULL DEFAULT 0,
  `looks` LONGTEXT ,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `start_time` (`start_time`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_daily_big_boss_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  `damage` BIGINT(20) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `start_time` (`start_time`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_daily_big_boss` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `rank` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `user_alliance_daily_boss_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `boss_index` int(10) DEFAULT '0',
  `boss_id` int(10) DEFAULT '0',
  `damage_hp` bigint(20) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `attacker_win` tinyint(1) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

create table `hero_super_attri` (
`id` bigint NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0',
`hero_gid` int NOT NULL DEFAULT '0' COMMENT '英雄的gid',
`attri_ids` varchar(200) NOT NULL DEFAULT '' COMMENT '当前每条属性在xml配置中的id',
`last_ids` varchar(200) NOT NULL DEFAULT '' COMMENT '上一次随机到的属性在xml配置中的id',
`attri_levels` varchar(100) NOT NULL DEFAULT '' COMMENT '每条属性对应的等级',
`attri_exps` varchar(100) NOT NULL DEFAULT '' COMMENT '每条属性目前的经验',
PRIMARY KEY(`id`),
KEY (`user_id`) USING BTREE
) DEFAULT CHARSET=utf8;

create table `hero_super_attri_reforge_log` (
`id` bigint NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0',
`hero_gid` int NOT NULL DEFAULT '0' COMMENT '英雄的gid',
`attri_ids` varchar(200) NOT NULL DEFAULT '' COMMENT '当前每条属性在xml配置中的id',
`attri_levels` varchar(200) NOT NULL DEFAULT '' COMMENT '每条属性对应的等级',
`lock_zero` int NOT NULL DEFAULT '0' COMMENT '锁住0条去重铸的次数',
`lock_one` int NOT NULL DEFAULT '0' COMMENT '锁住1条去重铸的次数',
`lock_two` int NOT NULL DEFAULT '0' COMMENT '锁住2条去重铸的次数',
`lock_three` int NOT NULL DEFAULT '0' COMMENT '锁住3条去重铸的次数',
`lock_four` int NOT NULL DEFAULT '0' COMMENT '锁住4条去重铸的次数',
`total_times` int NOT NULL DEFAULT '0' COMMENT '重铸的总次数',
`total_pieces` int NOT NULL DEFAULT '0' COMMENT '重铸的总消耗碎片数',
PRIMARY KEY(`id`),
KEY (`user_id`) USING BTREE
) DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_boss_finish_final_wave` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) unsigned NOT NULL,  
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `send_time` int(10) unsigned NOT NULL,  
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `alliance_name` varchar(500) DEFAULT '',
  `alliance_short_name` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_alliance_boss_increase_rate` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) unsigned NOT NULL,  
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `send_time` int(10) unsigned NOT NULL,  
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `increase_rate` int(11) DEFAULT 0 COMMENT '加成的数值',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `titan` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `name` varchar(200) DEFAULT NULL COMMENT '泰坦名字',
  `gid` int(11) DEFAULT '0',
  `advance_level` int(11) DEFAULT '0' COMMENT '泰坦阶数',
  `advance_stage` int(11) DEFAULT '0' COMMENT '泰坦小阶数',
  `status` int(11) DEFAULT '0' COMMENT '泰坦状态',
  `xp` int(11) DEFAULT '0' COMMENT '泰坦经验',
  `finish_time` int(11) DEFAULT '0',
  `stamina` int(11) DEFAULT '0' COMMENT '泰坦体力',
  `last_update_stamina_time` int(11) DEFAULT '0' COMMENT '上次更新体力时间',
  `troop_id` bigint(20) DEFAULT '0' COMMENT '泰坦是否出征 出征的时候值是部队id',
  `gold_buy_stamina_count` int(20) DEFAULT '0' COMMENT '泰坦体力今日黄金购买次数',
  `wear_skin` int(11) DEFAULT '0',
  `name_cd` INT(11) DEFAULT 0 NULL COMMENT 'gmt设置的改名cd',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `titan_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0' COMMENT '技能等级',
  `titan_type` int(11) DEFAULT '0' COMMENT '所属泰坦type',
  `status` int(11) DEFAULT '0' COMMENT '是否激活',
  `xp` int(11) DEFAULT '0' COMMENT '经验值',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `gid` (`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_building_queue_recycle` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) unsigned NOT NULL,  
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `send_time` int(10) unsigned NOT NULL,  
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `recycle_queue_time` int(11) DEFAULT 0 COMMENT '黄金队列补偿的时间，单位是秒',
  `mojo` int(11) DEFAULT 0 COMMENT '黄金队列补偿的具体钻石数',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_dungeon_pay_detail`  (
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `gid` int(11) NULL DEFAULT 0 COMMENT '购买商品ID',
  `state` int(11) NULL DEFAULT 0 COMMENT '购买状态',
  `reward` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '购买时对应的普通奖励数据',
  `buff_data` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '购买含有buff随机效果的内容',
  `refresh_buff_times` INT(11) DEFAULT 0 NULL COMMENT 'buff刷新次数',
  `payment_type` int(11) NULL DEFAULT NULL COMMENT '购买的支付类型',
  `last_update_second` int(11) NULL DEFAULT 0 COMMENT '最后更新时间',
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_uid_gid`(`user_id`, `gid`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索直购详情';

CREATE TABLE `titan_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `name` varchar(200) DEFAULT NULL COMMENT '日志名称 upgrade_titan：进阶，upgrade_titan_level：升级，upgrade_titan_skill：升级技能，titan_add_stamina：使用体力药水',
  `gid` int(11) DEFAULT '0',
  `before_level` int(11) DEFAULT '0' COMMENT '升级前等级',
  `after_level` int(11) DEFAULT '0' COMMENT '升级后等级',
  `before_xp` int(11) DEFAULT '0' COMMENT '升级前经验',
  `after_xp` int(11) DEFAULT '0' COMMENT '升级后经验',
  `before_advance_level` int(11) DEFAULT '0' COMMENT '进阶前等级',
  `after_advance_level` int(11) DEFAULT '0' COMMENT '进阶后等级',
  `before_advance_stage` int(11) DEFAULT '0' COMMENT '进阶前小阶数',
  `after_advance_stage` int(11) DEFAULT '0' COMMENT '进阶后小阶数',
  `before_stamina` int(11) DEFAULT '0' COMMENT '使用体力药水前体力',
  `after_stamina` int(11) DEFAULT '0' COMMENT '使用体力药水后体力',
  `before_skill_level` int(11) DEFAULT '0' COMMENT '升级技能前技能等级',
  `after_skill_level` int(11) DEFAULT '0' COMMENT '升级技能后技能等级',
  `operate_time` int(11) DEFAULT '0' COMMENT '操作时间',
  `equip_part_gid` INT(11) NULL DEFAULT 0,
  `equip_part_pre_lv` INT(11) NULL DEFAULT 0,
  `equip_part_after_lv` INT(11) NULL DEFAULT 0,
  `equip_skill_gid` INT(11) NULL DEFAULT 0,
  `equip_skill_pre_lv` INT(11) NULL DEFAULT 0,
  `equip_skill_after_lv` INT(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_new_lottery_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0' COMMENT '加入活动的时间戳',
  `total_times` int(11) DEFAULT '0' COMMENT '抽奖的次数',
  `luck_count` int(11) DEFAULT '0' COMMENT '幸运值',
  `box_status` varchar(100) DEFAULT '' COMMENT '宝箱领取状态，0=未满足,1=已满足未领取,2=已领取',
  `unbox` tinyint(4) DEFAULT '0' COMMENT '是否有未拆箱的宝箱，0=不存在,1=存在',
  `daily_free_times` int(11) DEFAULT '0' COMMENT '今日剩余免费次数',
  `last_free_play` bigint(20) DEFAULT '0' COMMENT '最近一次免费抽奖的时间戳，单位毫秒',
  `big_reward_luck` varchar(2000) DEFAULT '' COMMENT '抽到大奖时的幸运值，用于数据统计',
  `last_update_rank_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '最近一次更新自己排名的时间戳，单位毫秒',
  `local_mail_sent` tinyint(4) NOT NULL DEFAULT '0' COMMENT '结束后是否发放了本服排名奖励',
  `cross_mail_sent` tinyint(4) NOT NULL DEFAULT '0' COMMENT '结束后是否发放了跨服排名奖励',
  `big_reward` int(11) DEFAULT '0',
  `finish_new_tips` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_new_lottery_state` (
  `activity_id` bigint NOT NULL,
  `box_reward_sent` tinyint NOT NULL DEFAULT '0' COMMENT '未领取的宝箱奖励的发送情况，0=未发送，1=已发送',
  `local_rank_sent` tinyint NOT NULL DEFAULT '0' COMMENT '本服的排名奖励发送情况，0=未发送，1=已发送',
  `cross_rank_sent` tinyint NOT NULL DEFAULT '0' COMMENT '跨服的排名奖励发送情况，0=未发送，1=已发送',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_new_lottery_box_reward` (
  `id` bigint unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint NOT NULL COMMENT '玩家id',
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `reward_time` bigint NOT NULL DEFAULT '0' COMMENT '奖励发放时间',
  `box_index` int NOT NULL DEFAULT '0' COMMENT '宝箱的index，0起始',
  `title_str` varchar(1000) DEFAULT '' COMMENT '邮件的标题字符串',
  `content_str` varchar(1000) DEFAULT '' COMMENT '邮件的内容字符串',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_new_lottery_rank_reward` (
  `id` bigint unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint NOT NULL COMMENT '玩家id',
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `reward_time` bigint NOT NULL DEFAULT '0' COMMENT '奖励发放时间',
  `category` int NOT NULL DEFAULT '0' COMMENT '排行榜类型，0=本服，1=跨服',
  `board_rank` int NOT NULL DEFAULT '0' COMMENT '排行榜上的排名，1起始',
  `title_str` varchar(1000) DEFAULT '' COMMENT '邮件的标题字符串',
  `content_str` varchar(1000) DEFAULT '' COMMENT '邮件的内容字符串',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_chris_tree_user_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT 0,
  `act_id` bigint(20) DEFAULT 0,
  `score` int(11) DEFAULT 0,
  `server_id` int(11) DEFAULT 0,
  `group_id` int(11) DEFAULT 0,
  `alliance_name` varchar(200) DEFAULT '',
  `alliance_short_name` varchar(200) DEFAULT '',
  
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_rpc_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `rpc_name` varchar(1000) DEFAULT NULL,
  `device_id` varchar(1000) DEFAULT NULL,
  `device_model` varchar(1000) DEFAULT NULL,
  `create_time` bigint(20) NOT NULL DEFAULT '0',
  `login_channel` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `date_id` (`date_id`),
  KEY `rpc_name` (`rpc_name`(255)),
  KEY `device_id` (`device_id`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_super_carnival_war_ticket` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `city_level` int(10) NOT NULL DEFAULT '0' COMMENT '城市等级',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='跨服激战门票邮件';

CREATE TABLE `space_war_flag_ticket` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家id',
  `war_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '时空war id',
  `ticket_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送门票邮件的时间',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '这条记录创建的时间',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `ticket_time` (`ticket_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='时空发送门票的控制状态表';

CREATE TABLE `super_carnival_war_user_score_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `score` bigint(20) DEFAULT '0' COMMENT '单场战斗积分',
  `last_login_time` int(10) DEFAULT '0' COMMENT '玩家上一次sync消息的日期,格式是yyyyMMdd',
  `user_name` varchar(1000) DEFAULT '' COMMENT '玩家显示名称,包含serverId,玩家名字以及联盟简称',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='激战玩家单场战斗积分记录';


CREATE TABLE `super_carnival_war_alliance_score_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0' COMMENT '服务器id',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '联盟id',
  `score` bigint(20) DEFAULT '0' COMMENT '本次战斗积分',
  `alli_name` varchar(1000) DEFAULT '' COMMENT '联盟显示名称,包含联盟全称、简称和服务器id',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `alliance_id_normal` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='激战联盟单场战斗积分记录';

CREATE TABLE `super_carnival_war_battle_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `kill_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '击杀总数',
  `dead_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '损失总数',
  `atk_win` bigint(20) NOT NULL DEFAULT '0' COMMENT '进攻胜利次数',
  `def_win` bigint(20) NOT NULL DEFAULT '0' COMMENT '防守胜利次数',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '玩家激战战斗统计';

CREATE TABLE `super_carnival_war_flag_ticket` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '跨服激战war id',
  `ticket_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送门票邮件的时间',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '这条记录创建的时间',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `ticket_time` (`ticket_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='跨服激战发送门票的控制状态表';

CREATE TABLE `super_carnival_war_flag_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` int(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '-1' COMMENT '跳到对方服务器以后的城堡id',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户跨服激战跳服记录表,只在玩家第一次跳过去的时候记录，统计用';

CREATE TABLE `super_carnival_war_hospital` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `war_id` bigint(20) unsigned NOT NULL,
  `wound_map` longtext COMMENT '伤兵表',
  `treat_map` longtext COMMENT '正在治疗的士兵表',
  `treat_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='跨服激战医院';

CREATE TABLE `super_carnival_war_kill_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `war_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '激战开始的时间,不是本次战斗时间',
  `user_server_id` int(10) NOT NULL DEFAULT '0' COMMENT '玩家所属的serverId',
  `battle_server_id` int(10) NOT NULL DEFAULT '0' COMMENT '战斗发生的serverId',
  `kill_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '本次战斗击杀数量',
  `wound_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '本次战斗受伤数量',
  `dead_Count` bigint(20) NOT NULL DEFAULT '0' COMMENT '本次战斗死亡数量',
  `titan_dmg` double DEFAULT '0',
  `warplane_dmg` double DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_server_id` (`user_server_id`) USING BTREE,
  KEY `battle_server_id` (`battle_server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='跨服激战单场战损记录,统计表';


CREATE TABLE `super_cycle_war_batch_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `city_lvl` int(11) NOT NULL DEFAULT '0',
  `power_score` bigint(20) NOT NULL DEFAULT '0',
  `power_ext` longtext,
  `recruit_score` bigint(20) NOT NULL DEFAULT '0',
  `recruit_ext` longtext,
  `farm_score` bigint(20) NOT NULL DEFAULT '0',
  `farm_ext` longtext,
  `npc_score` bigint(20) NOT NULL DEFAULT '0',
  `npc_ext` longtext,
  `kill_score` bigint(20) NOT NULL DEFAULT '0',
  `kill_ext` longtext,
  `alliance_id` bigint(20) DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `user_name` varchar(1000) DEFAULT '' COMMENT '玩家显示名称,包含serverId,玩家名字以及联盟简称',
  `alli_name` varchar(1000) DEFAULT '' COMMENT '联盟显示名称,包含联盟全称、简称和服务器id',
  `carnival1_score` bigint(20) DEFAULT '0',
  `carnival2_score` bigint(20) DEFAULT '0',
  `carnival3_score` bigint(20) DEFAULT '0',
  `uuid_t` int(10) DEFAULT '0' COMMENT '消息生成的时间,格式是yyyyMMdd',
  `uuid_s` varchar(40) DEFAULT '' COMMENT '消息的UUID字符串',
  `carnival_rob_score` bigint(20) DEFAULT '0',
  `carnival_lost_score` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uuid_t` (`uuid_t`),
  KEY `uuid_s` (`uuid_s`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服大循环单次积分记录';

CREATE TABLE `super_cycle_war_batch_operation_uuid` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uuid_t` int(10) NOT NULL DEFAULT '0',
  `uuid_s` varchar(40) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uuid_s` (`uuid_s`),
  KEY `uuid_t` (`uuid_t`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `super_cycle_war_kill_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `def_user_map` longtext,
  `def_ip_map` longtext,
  `def_dev_map` longtext,
  `power_map` longtext,
  `recruit_map` longtext,
  `farm_map` longtext,
  `npc_map` longtext,
  `kill_map` longtext,
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='跨服大循环玩家击杀详细记录,算衰减之类的';

CREATE TABLE `user_anti_indulged` (
  `user_id` bigint(20) NOT NULL,
  `refresh_time_bj` int(11) DEFAULT NULL,
  `total_online_time` int(11) DEFAULT NULL,
  `today_online_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_alliance_bounty` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '联盟id',
  `alli_bound_status` int(11) NOT NULL DEFAULT '0' COMMENT '联盟的绑定状态，0=正常绑定  1=没有联盟  2=身处活动绑定之外的盟',
  `bounty_total` int(11) NOT NULL DEFAULT '0' COMMENT '贡献的全部联盟赏金',
  `bounty_mojo` int(11) NOT NULL DEFAULT '0' COMMENT '花费黄金购买的赏金',
  `buy_advanced_reward` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否购买了进阶奖励',
  `daily_mission_remain` int(11) NOT NULL DEFAULT '0' COMMENT '今日剩余的任务次数，包括免费的和付费的',
  `last_update_mission_remain` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次自动刷新每日任务次数，单位秒',
  `buy_mission_count` int(11) NOT NULL DEFAULT '0' COMMENT '今日用黄金购买每日任务次数',
  `last_update_buy_mission_count` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次购买任务次数的时间戳，单位秒',
  `refresh_mission_count` int(11) NOT NULL DEFAULT '0' COMMENT '今日用黄金刷新任务的次数',
  `last_update_refresh_mission_count` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次用黄金刷新任务次数的时间戳，单位秒',
  `board_missions` varchar(600) NOT NULL DEFAULT '' COMMENT '当前展示的任务，逗号分隔',
  `last_update_mission_board` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次自动更新榜上任务的时间戳，单位秒',
  `current_mission` varchar(100) NOT NULL DEFAULT '' COMMENT '当前领取的任务',
  `current_value` int(11) NOT NULL DEFAULT '0' COMMENT '当前任务的数值',
  `current_status` int(11) NOT NULL DEFAULT '0' COMMENT '当亲任务的状态',
  `mission_deadline` int(11) NOT NULL DEFAULT '0' COMMENT '当前任务的截止时间戳，单位秒',
  `mission_accepted` int(11) NOT NULL DEFAULT '0' COMMENT '接取任务的数量',
  `mission_completed` int(11) NOT NULL DEFAULT '0' COMMENT '完成任务的数量',
  `mission_overtime` int(11) NOT NULL DEFAULT '0' COMMENT '逾期任务的数量',
  `mission_waived` int(11) NOT NULL DEFAULT '0' COMMENT '放弃任务的数量',
  `free_rewards` varchar(500) NOT NULL DEFAULT '' COMMENT '免费的活动奖励，0=未满足，1=可领取，2=已领取',
  `paid_rewards` varchar(500) NOT NULL DEFAULT '' COMMENT '付费的活动奖励，0=未满足，1=可领取，2=已领取',
  `thumb_from_users` varchar(5000) NOT NULL DEFAULT '' COMMENT '为我点赞的联盟成员id以及时间戳，id和时间戳之间逗号分隔，每对之间分号分隔，时间戳单位秒',
  `thumb_count` int(11) NOT NULL DEFAULT '0' COMMENT '点赞数',
  `guided` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否进行过新手引导',
  `total_refresh_count` int(11) NOT NULL DEFAULT '0' COMMENT '刷新任务的总次数',
  `total_refresh_mojo` int(11) NOT NULL DEFAULT '0' COMMENT '刷新任务消耗的黄金',
  `last_update_time_int` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='联盟赏金活动, 用户数据';

CREATE TABLE `alliance_bounty_task_statistic` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `task_id` varchar(100) NOT NULL DEFAULT '' COMMENT '任务id',
  `task_type_id` varchar(100) NOT NULL DEFAULT '' COMMENT '任务类型id',
  `task_bounty` int NOT NULL DEFAULT '0' COMMENT '任务赏金',
  `task_time` int NOT NULL DEFAULT '0' COMMENT '任务时限，单位秒',
  `task_accepted` int NOT NULL DEFAULT '0' COMMENT '任务接取数',
  `task_completed` int NOT NULL DEFAULT '0' COMMENT '任务完成数',
    PRIMARY KEY (`id`),
  UNIQUE KEY `task_activity` (`task_id`, `activity_id`) USING BTREE,
  KEY `task_type_id` (`task_type_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT '联盟赏金活动, 任务的数据统计';


CREATE TABLE `alliance_bounty_event_status` (
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `begin_time` int(11) NOT NULL DEFAULT '0' COMMENT '活动的开始时间戳，单位秒',
  `end_time` int(11) NOT NULL DEFAULT '0' COMMENT '活动的结束时间戳，单位秒',
  `preview_mail_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '预告邮件的发送情况，0=未发送或活动已过期，1=已发送',
  `personal_reward_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '结束后个人未领奖励的发放情况，0=未发放，1=已发放',
  `alliance_reward_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '结束后联盟竞赛排行奖励的发放情况，0=未发放，1=已发放',
  `star_rank_reward_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '结束后星球排行奖励的发放情况，0=未发放，1=已发放',
  `start_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '活动开启，匹配服务器',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


create table `mail_alliance_bounty_activity` (
`id` bigint unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
`user_id` bigint NOT NULL COMMENT '玩家id',
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`sender` bigint NOT NULL DEFAULT '0' COMMENT '发送者',
`receiver` bigint NOT NULL DEFAULT '0' COMMENT '接收者',
`mail_type` int NOT NULL DEFAULT '0' COMMENT '邮件类型',
`send_time` bigint NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
`title` bigint unsigned NOT NULL COMMENT '邮件标题id',
`content` bigint unsigned NOT NULL COMMENT '邮件内容id',
`reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
`title_text_id` varchar(100) NOT NULL DEFAULT '' COMMENT '邮件标题的配置id',
`content_text_id` varchar(100) NOT NULL DEFAULT '' COMMENT '邮件内容的配置id',
`ext_value` int NOT NULL DEFAULT '0' COMMENT '排名邮件中的名次，预告邮件中的人数，个人奖励邮件不使用默认为0',
`title_text` varchar(2000) NOT NULL DEFAULT '' COMMENT '标题文本',
`content_text` varchar(2000) NOT NULL DEFAULT '' COMMENT '内容文本',
`left_column` varchar(200) NOT NULL DEFAULT '' COMMENT '左列的名称',
`right_column` varchar(200) NOT NULL DEFAULT '' COMMENT '右列的名称',
`ranks` varchar(3000) NOT NULL DEFAULT '' COMMENT '前10名的json字符串',
PRIMARY KEY(`id`),
KEY(`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_chat_audit` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `at_user_id` bigint(20) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `send_time` bigint(20) NOT NULL DEFAULT '0',
  `message` varchar(10000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='联盟聊天审核的缓存';

CREATE TABLE `titan_skin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `titan_type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `name` varchar(200) DEFAULT NULL COMMENT '泰坦名字',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0' COMMENT '皮肤星级',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`gid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_zombie_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `health` int(11) DEFAULT '0',
  `intimacy` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`) 
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_bounty_prob_decay` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL DEFAULT '0',
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `decay_type` int NOT NULL DEFAULT 0 COMMENT '任务衰减类型，0=衰减，1=刷新间隔',
  `task_type` varchar(100) NOT NULL DEFAULT '0' COMMENT '活动类型',
  `when_refresh` int DEFAULT 0 COMMENT '目前的手动刷新次数',
  `task_id` varchar(100) DEFAULT '' COMMENT '任务id',
  `request_count` int NOT NULL DEFAULT '0' COMMENT '该请求的次数',
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='联盟赏金活动, 用户数据';

CREATE TABLE `user_power_improve_act_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `score` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动总积分',
  `power` bigint(20) NOT NULL DEFAULT '0' COMMENT '战力增长',
  `task_score` varchar(1000) NOT NULL DEFAULT '' COMMENT '任务积分',
  `task_target` varchar(1000) NOT NULL DEFAULT '' COMMENT '目标积分',
  `task_status` varchar(255) NOT NULL DEFAULT '' COMMENT '任务状态 list [0:未领取，1:已领取]',
  `refresh_time` bigint(20) NOT NULL DEFAULT '0',
  `power_record` varchar(1000) NOT NULL DEFAULT '' COMMENT '进入活动时的战力记录，宝宝的经验值和亲密度拆开记',
  `rank_rewarded` TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`),
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8;

CREATE TABLE `user_power_improve_act_info` (
  `activity_id` bigint(20) NOT NULL,
  `owner_id` bigint(20) DEFAULT '0',
  `type` int(11) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `end_view_time` int(11) DEFAULT '0',
  `personal_reward_status` tinyint(1) DEFAULT '0',
  `rank_reward_status` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_open_power_improve` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `rank` int(11) NOT NULL DEFAULT '0' COMMENT '排名邮件中的名次，个人奖励邮件不使用默认为0',
  `score` bigint(20) NOT NULL DEFAULT '0' COMMENT '排名邮件中的积分，个人奖励邮件不使用',
  `ranks` varchar(3000) NOT NULL DEFAULT '' COMMENT '前10名的json字符串',
  `task_type` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_open_power_improve_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT '0',
  `user_id` bigint(20) DEFAULT '0',
  `type` int(11) DEFAULT '0',
  `target` bigint(20) DEFAULT NULL,
  `time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_power_record` (
  `user_id` bigint(20) unsigned NOT NULL,
  `troop` int(10) NOT NULL DEFAULT '0',
  `building` int(10) unsigned NOT NULL DEFAULT '0',
  `academy_tech` int(10) unsigned NOT NULL DEFAULT '0',
  `defence` int(10) unsigned NOT NULL DEFAULT '0',
  `equip` int(10) NOT NULL DEFAULT '0',
  `pure` int(10) NOT NULL DEFAULT '0',
  `pet` int(11) DEFAULT '0',
  `badge` int(11) DEFAULT '0',
  `hero` int(11) DEFAULT '0',
  `zombie_gene` int(11) DEFAULT '0' COMMENT '生化基因带来的战力加成值',
  `armament` int(11) DEFAULT '0' COMMENT '军备战斗力',
  `decorate` INT(11) NULL DEFAULT 0,
  `fighter` int(11) DEFAULT 0 NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_anniversary_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `enter_city_level` int(11) NOT NULL DEFAULT '0' COMMENT '参加活动的主城等级，0起始',
  `last_pop_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '最近一次弹窗时间戳，单位毫秒',
  `pop_count` INT(11) DEFAULT 0 NOT NULL COMMENT '当日累计弹出次数',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='周年活动, 用户数据';


CREATE TABLE `user_power_assess` (
  `user_id` bigint NOT NULL,
  `assess_power` bigint NOT NULL DEFAULT '0' COMMENT '总战力评分',
  `building_power` bigint NOT NULL DEFAULT '0' COMMENT '建筑战力评分',
  `equip_power` bigint NOT NULL DEFAULT '0' COMMENT  '装备战力评分',
  `titan_power` bigint NOT NULL DEFAULT '0' COMMENT  'titan战力评分',
  `zombie_power` bigint NOT NULL DEFAULT '0' COMMENT  '僵尸宝宝战力评分',
  `hero_power` bigint NOT NULL DEFAULT '0' COMMENT  '副官战力评分',
  `building_power_16842755` bigint NOT NULL DEFAULT '0' COMMENT '主城gid=16842755战力评分',
  `building_level_16842755` bigint NOT NULL DEFAULT '0' COMMENT '主城gid=16842755等级',
  `building_power_16842780` bigint NOT NULL DEFAULT '0' COMMENT '车厂gid=16842780战力评分',
  `building_level_16842780` bigint NOT NULL DEFAULT '0' COMMENT '车厂gid=16842780等级',
  `building_power_16842783` bigint NOT NULL DEFAULT '0' COMMENT '科技车间gid=16842783战力评分',
  `building_level_16842783` bigint NOT NULL DEFAULT '0' COMMENT '科技车间gid=16842783等级',
  `building_power_16842761` bigint NOT NULL DEFAULT '0' COMMENT '勇士营地gid=16842761战力评分',
  `building_level_16842761` bigint NOT NULL DEFAULT '0' COMMENT '勇士营地gid=16842761等级',
  `building_power_16842782` bigint NOT NULL DEFAULT '0' COMMENT '机械工厂gid=16842782战力评分',
  `building_level_16842782` bigint NOT NULL DEFAULT '0' COMMENT '机械工厂gid=16842782等级',
  `building_power_16842757` bigint NOT NULL DEFAULT '0' COMMENT '医院gid=16842757战力评分',
  `building_level_16842757` bigint NOT NULL DEFAULT '0' COMMENT '医院gid=16842757等级',
  `building_power_16842759` bigint NOT NULL DEFAULT '0' COMMENT '科研中心gid=16842759战力评分',
  `building_level_16842759` bigint NOT NULL DEFAULT '0' COMMENT '科研中心gid=16842759等级',
  `building_power_16908299` bigint NOT NULL DEFAULT '0' COMMENT '训练场gid=16908299战力评分',
  `building_level_16908299` bigint NOT NULL DEFAULT '0' COMMENT '训练场gid=16908299等级',
  `building_power_16908301` bigint NOT NULL DEFAULT '0' COMMENT '康复营地gid=16908301战力评分',
  `building_level_16908301` bigint NOT NULL DEFAULT '0' COMMENT '康复营地gid=16908301等级',
  `equip_power_type_1` bigint NOT NULL DEFAULT '0' COMMENT '装置评分类型1，装置总等级',
  `equip_level_type_1` bigint NOT NULL DEFAULT '0' COMMENT '装置评分类型1，level',
  `equip_power_type_2` bigint NOT NULL DEFAULT '0' COMMENT '装置评分类型2，紫色及以上装置数量',
  `equip_level_type_2` bigint NOT NULL DEFAULT '0' COMMENT '装置评分类型2，紫色及以上装置数量',
  `equip_power_type_3` bigint NOT NULL DEFAULT '0' COMMENT '装置评分类型3，外设总等级',
  `equip_level_type_3` bigint NOT NULL DEFAULT '0' COMMENT '装置评分类型3，外设总等级',
  `equip_power_type_4` bigint NOT NULL DEFAULT '0' COMMENT '装置评分类型4，3阶及以上外设数量',
  `equip_level_type_4` bigint NOT NULL DEFAULT '0' COMMENT '装置评分类型4，3阶及以上外设数量',
  `titan_power_type_1` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型1，源神等级',
  `titan_level_type_1` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型1，源神等级',
  `titan_power_type_2` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型2，源神进化阶级',
  `titan_level_type_2` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型2，源神进化阶级',
  `titan_power_type_3` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型3，源神天赋等级',
  `titan_level_type_3` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型3，源神天赋等级',
  `titan_power_type_4` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型4，女皇等级',
  `titan_level_type_4` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型4，女皇等级',
  `titan_power_type_5` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型5，女皇进化阶级',
  `titan_level_type_5` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型5，女皇进化阶级',
  `titan_power_type_6` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型6，女皇天赋等级',
  `titan_level_type_6` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型6，女皇天赋等级',
  `zombie_power_type_1` bigint NOT NULL DEFAULT '0' COMMENT '宝宝评分类型1，宝宝治疗总等级',
  `zombie_level_type_1` bigint NOT NULL DEFAULT '0' COMMENT '宝宝评分类型1，宝宝治疗总等级',
  `zombie_power_type_2` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型2，宝宝亲密总等级',
  `zombie_level_type_2` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型2，宝宝亲密总等级',
  `zombie_power_type_3` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型3，生化科技总等级',
  `zombie_level_type_3` bigint NOT NULL DEFAULT '0' COMMENT '泰坦评分类型3，生化科技总等级',
  `hero_power_type_1` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型1，上任紫色及以上副官数量',
  `hero_level_type_1` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型1，上任紫色及以上副官数量',
  `hero_power_type_2` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型2，上任副官总等级',
  `hero_level_type_2` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型2，上任副官总等级',
  `hero_power_type_3` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型3，上任副官星级总阶级',
  `hero_level_type_3` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型3，上任副官星级总阶级',
  `hero_power_type_4` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型4，上任副官技能总等级',
  `hero_level_type_4` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型4，上任副官技能总等级',
  `hero_power_type_5` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型5，上任副官突破技能总等级',
  `hero_level_type_5` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型5，上任副官突破技能总等级',
  `hero_power_type_6` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型6，上任副官超凡属性总等级',
  `hero_level_type_6` bigint NOT NULL DEFAULT '0' COMMENT '副官评分类型6，上任副官超凡属性总等级',
  `fighter_power_type_1` BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型1，战机总等级',
  `fighter_level_type_1` BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型1，战机总等级',
  `fighter_power_type_2` BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型2，战机总阶级',
  `fighter_level_type_2` BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型2，战机总阶级',
  `fighter_power_type_3` BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型3，技能总等级',
  `fighter_level_type_3` BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型3，技能总等级',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_change_name_sys` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `old_name` varchar(100) DEFAULT NULL,
  `new_name` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_merge_change_name` (
  `user_id` bigint(20) NOT NULL,
  `old_name` varchar(100) DEFAULT NULL,
  `new_name` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_dungeon_explorer_unused_item_reward` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `item_num` bigint(20) DEFAULT '0' COMMENT '道具个数',
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='地牢探索未用道具奖励补发邮件';

CREATE TABLE `mail_new_lottery_top10` (
  `id` bigint unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint NOT NULL COMMENT '玩家id',
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_team_racing_rank_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


 CREATE TABLE `mail_team_racing_top_ten` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


 CREATE TABLE `mail_team_racing_untake_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


 CREATE TABLE `team_racing_activity_state` (
   `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
   `start_time` int(11) DEFAULT NULL COMMENT '开始时间',
   `end_match_second` int(11) DEFAULT NULL COMMENT '结束匹配秒时间戳',
   `end_fight_second` int(11) DEFAULT NULL COMMENT '结束战斗秒时间戳',
   `end_show_second` int(11) DEFAULT NULL COMMENT '结束展示秒时间戳',
   `group_id` int(11) DEFAULT NULL COMMENT '分组Id',
   `is_send_reward` int(11) NOT NULL DEFAULT '0' COMMENT '是否发奖,0:没有,1:已经发奖',
   `update_time` int(11) DEFAULT NULL COMMENT '创建时间字段',
   `is_send_lvl_reward` int(11) NOT NULL DEFAULT '0' COMMENT '是否补发奖励,0:没有,1:已经发奖',
   `is_send_reward_all_success` int(11) NOT NULL DEFAULT '0' COMMENT '是否完成了所有奖励的发放',
   `is_clear_apply_request` int(11) DEFAULT '0' COMMENT '是不是战斗期删除了所有的入队申请',
   `is_send_user_score_rank_rwds` INT(11) NULL DEFAULT 0,
   PRIMARY KEY (`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='组队竞赛活动状态数据表';

 CREATE TABLE `team_racing_join_request` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL,
   `team_id` bigint(20) DEFAULT NULL COMMENT '小队Id',
   `req_time` bigint(20) DEFAULT '0' COMMENT '申请时间',
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   PRIMARY KEY (`id`) USING BTREE,
   KEY `idx_team_id` (`team_id`,`activity_id`) USING BTREE,
   KEY `idx_uid` (`user_id`,`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='加入组队申请数据表';

 CREATE TABLE `team_racing_team_info` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `name` varchar(100) DEFAULT NULL COMMENT '队名',
   `short_name` varchar(1000) DEFAULT NULL COMMENT '短队名',
   `language` int(10) DEFAULT NULL COMMENT '队长的语言',
   `alli_id` bigint(20) DEFAULT NULL COMMENT '队长的联盟id',
   `member_num` int(10) DEFAULT '0' COMMENT '队员数目',
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   `score` bigint(20) DEFAULT NULL COMMENT '当前分值',
   `mvp_score` int(11) DEFAULT NULL COMMENT 'mvp积分',
   `update_time` bigint(20) DEFAULT NULL COMMENT '更新时间:毫秒',
   `limit_lv` INT(11) NULL DEFAULT 0 COMMENT '限制加入的车辆等级',
   `limit_color` INT(11) NULL DEFAULT 0 COMMENT '限制加入的车辆品质等级',
   `total_color` DOUBLE NULL DEFAULT 0 COMMENT '队伍中个人车辆的grow的和的和',
   `total_lv` INT(11) NULL DEFAULT 0 COMMENT '队伍中个人车辆的等级的和',
   `server_id` INT(11) NULL DEFAULT 0 COMMENT 'team所属于服务器的Id',
   `member_data` VARCHAR(3000) NULL COMMENT '成员数据',
   PRIMARY KEY (`id`) USING BTREE,
   UNIQUE KEY `idx_name` (`activity_id`,`name`) USING BTREE,
   KEY `idx_member_num_act_id` (`activity_id`,`member_num`,`alli_id`) USING BTREE,
   KEY `idx_actId` (`activity_id`,`member_num`,`language`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `user_team_racing_act` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL DEFAULT '0',
   `activity_id` bigint(20) NOT NULL DEFAULT '0',
   `enter_time` bigint(20) DEFAULT '0',
   `team_id` bigint(20) DEFAULT '0' COMMENT '所属队伍Id',
   `team_rank` bigint(20) DEFAULT '0' COMMENT '角色:队长,1;队员,0;被踢出,-1;队伍解散:-2;主动离开,-3,后面三个状态均作为记录',
   `mvp` int(11) DEFAULT NULL COMMENT 'mvp标识,1=mvp,其他=普通',
   `refresh_time` int(11) DEFAULT NULL COMMENT '每日刷新时间',
   `daily_low_trap` int(10) DEFAULT '0' COMMENT '玩家道具抽车',
   `daily_mojo_trap` int(10) DEFAULT '0' COMMENT '玩家黄金抽卡',
   `daily_hig_trap` int(10) DEFAULT '0' COMMENT '玩家礼包抽卡',
   `total_low_trap` int(10) DEFAULT '0',
   `total_mojo_trap` int(10) DEFAULT '0',
   `total_hig_trap` int(10) DEFAULT '0',
   `fight_num` int(10) DEFAULT '0',
   `game_score` bigint(20) DEFAULT '0' COMMENT '战斗的分值,增加值同时像商店积分累加',
   `store_score` bigint(20) DEFAULT '0' COMMENT '购买时会扣除当前积分',
   `lvl_rwds` varchar(100) DEFAULT '',
   `max_score` bigint(20) DEFAULT '0' COMMENT '玩家当前活动最高积分,仅在战斗期产生了大于此值时更新',
   `decompose_list` varchar(100) DEFAULT '',
   `game_key` varchar(100) DEFAULT '',
   `finish_tutorial` tinyint(4) DEFAULT '0',
   `hang_up_time` bigint(20) DEFAULT '0' COMMENT '挂机时间',
   `hang_up_cnt` int(10) DEFAULT '0' COMMENT '挂机获得数',
   `is_record_used_motor` int(11) DEFAULT '0' COMMENT '进队时的等级同步1,第一次战斗发生时的等级设置2,默认值0',
   `used_motor_level` int(11) DEFAULT NULL COMMENT '匹配使用的车等级数据',
   `used_motor_color` int(11) DEFAULT NULL COMMENT '匹配使用的车品质等级数据',
   `motor_color_when_fight` int(11) DEFAULT NULL COMMENT '战斗使用的车品质等级数据',
   `motor_level_when_fight` int(11) DEFAULT NULL COMMENT '战斗使用的车等级数据',
   `team_score_rwds` varchar(100) DEFAULT '',
   `need_forbidden_times` int(11) DEFAULT NULL COMMENT '出现s后限制计次',
   `already_get_conf_ids` varchar(2048) DEFAULT NULL COMMENT '已经抽到的车型品质数据',
   `is_send_untake_reward` int(11) DEFAULT '0' COMMENT '是否领取了为零的里程碑奖励',
   `daily_try_times` int(11) DEFAULT '0' COMMENT '玩家试玩次数',
   PRIMARY KEY (`id`) USING BTREE,
   UNIQUE KEY `idx_uid_actId` (`user_id`,`activity_id`) USING BTREE,
   KEY `idx_tid_actId` (`team_id`,`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户组队副本表';

 CREATE TABLE `user_team_racing_motor_info` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户Id',
   `conf_id` int(10) DEFAULT '0' COMMENT '所属于的配置id',
   `gid` int(10) DEFAULT '0' COMMENT '用来显示用的id',
   `level` int(10) DEFAULT '0' COMMENT '等级',
   `color` int(10) DEFAULT '0' COMMENT '品质条目id',
   `xp` int(10) DEFAULT '0' COMMENT '提升值',
   `oil` float DEFAULT '0' COMMENT '油量',
   `speed` float DEFAULT '0' COMMENT '速度',
   `used` tinyint(4) DEFAULT '0' COMMENT '是不是被使用',
   `grow` int(10) DEFAULT '0' COMMENT '增强数值',
   `grow_oil` float DEFAULT '0' COMMENT '增长率',
   `grow_speed` float DEFAULT '0' COMMENT '速度增长率',
   `is_new` tinyint(4) DEFAULT '1' COMMENT '是不是新抽到的',
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   PRIMARY KEY (`id`) USING BTREE,
   KEY `user_id` (`user_id`,`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `user_team_racing_score_log` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户ID',
   `run_idx` int(10) DEFAULT '0' COMMENT '购买的条目的id',
   `run_score` int(10) DEFAULT '0' COMMENT '购买条目中的个数',
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   PRIMARY KEY (`id`) USING BTREE,
   KEY `user_id` (`user_id`,`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `user_flame_log` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `flame` int(11) DEFAULT NULL,
   `free_flame` int(11) DEFAULT NULL,
   `gm_flame` int(11) DEFAULT NULL,
   `date_id` int(11) DEFAULT NULL,
   `create_time` bigint(20) DEFAULT NULL,
   `game_order_id` varchar(45) DEFAULT NULL,
   `server_id` int(11) DEFAULT NULL,
   `uuid_str` varchar(45) DEFAULT NULL,
   `sync_state` tinyint(1) DEFAULT NULL,
   `refund_flame` INT NULL,
   `refund_free_flame` INT NULL,
   `refund_gm_flame` INT NULL,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE,
   KEY `date_id` (`date_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `payment_refund_flame` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `source_order_id` varchar(1000) DEFAULT '',
   `refund_time` bigint(20) DEFAULT NULL,
   `payment_channel` varchar(1000) DEFAULT '',
   `create_time` bigint(20) DEFAULT '0',
   `order_info` text,
   `detail_info` text,
   `extra_google` bigint(20) DEFAULT '0',
   `extra_mojo` bigint(20) DEFAULT '0',
   `extra_free_mojo` bigint(20) DEFAULT '0',
   `extra_food` bigint(20) DEFAULT '0',
   `extra_oil` bigint(20) DEFAULT '0',
   `extra_iron` bigint(20) DEFAULT '0',
   `extra_rareearth` bigint(20) DEFAULT '0',
   `refund_flame` INT NULL,
   `refund_free_flame` INT NULL,
   `refund_gm_flame` INT NULL,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `uranium_card` (
   `user_id` bigint(20) NOT NULL,
   `start_time` bigint(20) DEFAULT NULL,
   `end_time` bigint(20) DEFAULT NULL,
   `last_reward_time` bigint(20) DEFAULT NULL,
   PRIMARY KEY (`user_id`),
   UNIQUE KEY `user_id_UNIQUE` (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_welfare` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_world_mission_rewarded` (
  `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `gid` bigint DEFAULT 0,
    `target_1_rewarded` tinyint DEFAULT 0,
    `target_2_rewarded` tinyint DEFAULT 0,
    `target_3_rewarded` tinyint DEFAULT 0,
    `target_4_rewarded` tinyint DEFAULT 0,
    `target_5_rewarded` tinyint DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_connect_line_task_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `tasks` varchar(4000) DEFAULT NULL,
  `last_login_day` int(11) DEFAULT NULL,
  `cur_stage` INT(11) NULL DEFAULT '1',
  `last_stage` INT(11) NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `user_connect_line_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `task_ids` varchar(4000) DEFAULT NULL,
  `states` varchar(1000) DEFAULT NULL,
  `lvl_rwds` varchar(256) DEFAULT NULL,
  `star_num` INT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8;


CREATE TABLE `user_big_hit_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `hit_num` int(11) DEFAULT '0',
  `hit_mojo` int(11) DEFAULT '0',
  `buy_status` int(11) DEFAULT '0',
  `take_reward_status` int(11) DEFAULT '0',
  `tasks` varchar(2000) DEFAULT NULL,
  `last_login_day` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `user_cumu_login_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL COMMENT '第一次参与活动时间',
  `buy_status` int(11) DEFAULT '0',
  `take_free_reward_status` int(11) DEFAULT '0',
  `take_paid_reward_status` int(11) DEFAULT '0',
  `cumu_days` int(11) DEFAULT '0',
  `free_cumu_days` int(11) DEFAULT '0',
  `free_login_time` int(11) DEFAULT '0',
  `paied_login_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_big_hit_auto_get_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_connect_line_auto_get_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_novice_guidance_status_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_type` int(20) NOT NULL,
  `activity_id` BIGINT(20) DEFAULT 0 NULL,
  `status` int(11) DEFAULT '0',
  `update_time_int` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_alliance_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `alliance_rank` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_item` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT NULL,
   `count` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_shop` (
   `user_id` bigint(20) NOT NULL,
   `shop_items` varchar(50) NOT NULL,
   `refresh_count` int(11) DEFAULT '0',
   `last_refresh_time` int(11) DEFAULT '0',
   PRIMARY KEY (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_inspire_user` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `act_id` bigint(20) DEFAULT NULL,
   `alli_id` bigint(20) DEFAULT NULL,
   `count` int(11) DEFAULT NULL,
   `total` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act_alli` (`act_id`,`alli_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_valley_war` (
   `id` bigint(20) NOT NULL,
   `user_id` bigint(20) DEFAULT NULL,
   `sender` bigint(20) NOT NULL,
   `receiver` bigint(20) NOT NULL,
   `mail_type` int(5) NOT NULL,
   `title` bigint(20) NOT NULL DEFAULT '0',
   `content` bigint(20) NOT NULL DEFAULT '0',
   `reward` varchar(1000) DEFAULT NULL,
   `send_time` int(10) DEFAULT '0',
   `war_id` bigint(20) DEFAULT '0',
   `alli_id` bigint(20) DEFAULT '0',
   `alli_str` varchar(1000) DEFAULT NULL,
   `notice_type` int(5) DEFAULT '0',
   `rank` int(5) DEFAULT '0',
   `name` varchar(1000) DEFAULT NULL,
   `alli_name` varchar(1000) DEFAULT NULL,
   `a_list` longtext,
   `score1` int(11) DEFAULT '0',
   `att_count1` int(11) DEFAULT '0',
   `lost_power1` bigint(20) DEFAULT '0',
   `power1` bigint(20) DEFAULT '0',
   `score2` int(11) DEFAULT '0',
   `att_count2` int(11) DEFAULT '0',
   `lost_power2` bigint(20) DEFAULT '0',
   `power2` bigint(20) DEFAULT '0',
   `ext` varchar(4000) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `id_unique` (`id`) USING BTREE,
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `operate_valley_item_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20)  DEFAULT '0',
  `uid` bigint(20) DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0' ,
  `city_level` int(11) DEFAULT '0',
  `name` varchar(1000) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0' ,
  `count` int(11) DEFAULT '0' ,
  `current_pay` float DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_valley_item_use_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20)  DEFAULT '0',
  `uid` bigint(20) DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0' ,
  `city_level` int(11) DEFAULT '0',
  `name` varchar(1000) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0' ,
  `count` int(11) DEFAULT '0' ,
  `current_pay` float DEFAULT '0',
  `ftype` varchar(1000) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT '0' ,
  `node_id` int(11) DEFAULT '0' ,
  `target_user_id` bigint(20) DEFAULT '0' ,
  `target_user_name` varchar(1000) DEFAULT '0' ,
  `target_user_city_lv` int(11) DEFAULT '0' ,
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `target_user_id` (`target_user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_donate_user` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL,
   `act_id` bigint(20) NOT NULL,
   `point` int(11) NOT NULL DEFAULT '0',
   `status` varchar(45) DEFAULT NULL,
   `counts` varchar(45) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act` (`act_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_user_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL,
   `act_id` bigint(20) NOT NULL,
   `score` int(11) NOT NULL DEFAULT '0',
   `status` varchar(45) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act` (`act_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_valley_war_log` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL DEFAULT '0',
   `uid` bigint(20) NOT NULL DEFAULT '0',
   `date_id` int(11) DEFAULT '0',
   `last_time` int(11) DEFAULT '0',
   `city_level` int(11) DEFAULT '0',
   `alliance_id` bigint(20) DEFAULT '0',
   `activity_id` bigint(20) DEFAULT '0',
   `act_status` int(11) DEFAULT '0',
   `score` int(11) DEFAULT '0',
   `alliance_score` int(11) DEFAULT '0',
   `donate_coin` int(11) DEFAULT '0',
   `payment_coin` int(11) DEFAULT '0',
   `inspire_coin` int(11) DEFAULT '0',
   `item_buy_coin` int(11) DEFAULT '0',
   `shop_refresh_coin` int(11) DEFAULT '0',
   `attack_item` int(11) DEFAULT '0',
   `defend_item` int(11) DEFAULT '0',
   `compose_item` int(11) DEFAULT '0',
   `defend_item_score` INT NULL DEFAULT 0,
   `inspire_score` INT NULL DEFAULT 0,
   `spy_score` INT NULL DEFAULT 0,
   `attack_item_score` INT NULL DEFAULT 0,
   `attack_break_item_score` INT NULL DEFAULT 0,
   `kill_score` INT NULL DEFAULT 0,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE,
   KEY `uid` (`uid`) USING BTREE,
   KEY `date_id` (`date_id`) USING BTREE,
   KEY `activity_id` (`activity_id`) USING BTREE
 ) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_honour_building` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `duration` int(10) DEFAULT '0',
  `text_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_login_code_err` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `device_id` varchar(1000) DEFAULT NULL,
  `date_id` int(11) DEFAULT '0',
  `err_num` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_safe_code` (
  `user_id` bigint(20) NOT NULL,
  `use_safe_code` tinyint(1) DEFAULT '0',
  `safe_code_id` int(10) DEFAULT '0',
  `safe_code` varchar(1000) NOT NULL,
  `login_code` varchar(1000) NOT NULL,
  `safe_device` varchar(1000) NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_safe_code_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `tag_desc` varchar(1000) NOT NULL,
  `tag_device` varchar(1000) NOT NULL,
  `tag_ip` varchar(1000) NOT NULL,
  `tag_idfa` varchar(1000) NOT NULL,
  `tag_google_id` varchar(1000) NOT NULL,
  `safe_code_id` int(1) DEFAULT '0',
  `safe_code` varchar(1000) NOT NULL,
  `login_code` varchar(1000) NOT NULL,
  `safe_device` varchar(1000) NOT NULL,
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_payment_duplicate` (
   `id` bigint(20) NOT NULL,
   `user_id` bigint(20) NOT NULL,
   `sender` bigint(20) NOT NULL,
   `receiver` bigint(20) NOT NULL,
   `mail_type` int(5) NOT NULL,
   `title` bigint(20) DEFAULT '0',
   `content` bigint(20) DEFAULT '0',
   `reward` varchar(1000) DEFAULT NULL,
   `send_time` int(10) DEFAULT '0',
   `coin` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id_normal` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_daily_transport` (
  `user_id` BIGINT (20) NOT NULL,
  `assist_count` INT (11) DEFAULT 0 COMMENT '援助他人次数',
  `assist_me_count` INT (11) DEFAULT 0 COMMENT '被援助次数',
  `update_time` BIGINT (20) DEFAULT 0 COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `rally_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `rally_id` bigint(20) DEFAULT NULL,
  `rally_leader_id` bigint(20) DEFAULT NULL,
  `rally_leader_pos` bigint(20) DEFAULT NULL,
  `rally_soldier_num` bigint(20) DEFAULT NULL,
  `rally_target_id` bigint(20) DEFAULT NULL,
  `rally_target_build` bigint(20) DEFAULT NULL,
  `rally_target_pos` bigint(20) DEFAULT NULL,
  `rally_target_reinforce` bigint(20) DEFAULT NULL,
  `rally_start_time` bigint(20) DEFAULT NULL,
  `rally_cancel_time` bigint(20) DEFAULT NULL,
  `rally_type` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_transport_limit` (
  `user_id` BIGINT (20) NOT NULL,
  `assist_count` INT (11) DEFAULT 0 COMMENT '援助他人次数',
  `assist_me_count` INT (11) DEFAULT 0 COMMENT '被援助次数',
  `update_time` BIGINT (20) DEFAULT 0 COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_item` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT '0',
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT '0',
   `count` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_building` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT '0',
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT '0',
   `x` int(11) DEFAULT '0',
   `y` int(11) DEFAULT '0',
   `units` varchar(100) null,
   `base_id` bigint null,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_user_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `user_id` bigint(20) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT '0' COMMENT '绑定联盟，未绑定是0',
   `score` int(11) DEFAULT '0',
   `status` varchar(45) DEFAULT NULL,
   `lottery` varchar(10) DEFAULT NULL,
   `alliance_pay` tinyint(4) DEFAULT '0',
   `server_pay` tinyint(4) DEFAULT '0',
   `lottery_reward` tinyint(4) DEFAULT '0',
   `guide` tinyint(4) DEFAULT '0',
   `alli_noti` tinyint(4) DEFAULT '0',
   `alli_like` int(11) DEFAULT '0',
   `svr_like` int(11) DEFAULT '0',
   `refresh_time` bigint(20) DEFAULT '0',
   `popup` TINYINT NULL DEFAULT 0,
   `finish_new_tips` varchar(100) DEFAULT NULL,
   `alliance_new_tips` varchar(100) DEFAULT NULL,
   `server_new_tips` varchar(100) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_user` (`act_id`,`user_id`),
   KEY `user` (`user_id`) USING BTREE,
   KEY `act_alli` (`act_id`,`alliance_id`,`score`) USING BTREE,
   KEY `act_score` (`act_id`,`score`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_alliance_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT NULL,
   `score` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_alli` (`act_id`,`alliance_id`) USING BTREE,
   KEY `alli` (`alliance_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_buff` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `gid` int(11) DEFAULT NULL COMMENT 'buff的gid',
   `level` int(11) DEFAULT NULL,
   `expire_time` bigint(20) DEFAULT NULL COMMENT 'buff结束时间，单位是毫秒',
   `default_skin` tinyint(4) DEFAULT NULL COMMENT '是否是当前生效的皮肤',
   PRIMARY KEY (`id`),
   UNIQUE KEY `gid` (`gid`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_group_purchasing` (
   `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
   `user_id` bigint(20) NOT NULL COMMENT '玩家id',
   `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
   `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
   `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
   `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
   `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
   `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
   `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
   `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
   `notice_type` int(5) DEFAULT '0',
   `rank_index` int(11) DEFAULT '0',
   `score` int(11) DEFAULT '0',
   `title_text` varchar(100) DEFAULT NULL,
   `content_text` varchar(500) DEFAULT NULL,
   `buff_gid` INT NULL DEFAULT 0,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_user_team_racing_rank_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_user_team_racing_top_ten` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `sender` bigint(20) NOT NULL,
   `receiver` bigint(20) NOT NULL,
   `mail_type` int(5) NOT NULL,
   `title` bigint(20) NOT NULL DEFAULT '0',
   `content` bigint(20) NOT NULL DEFAULT '0',
   `reward` varchar(5000) DEFAULT NULL,
   `send_time` int(10) DEFAULT '0',
   `activity_id` bigint(20) DEFAULT '0',
   `activity_type` int(5) DEFAULT '0',
   `loc_user` bigint(20) DEFAULT '0',
   `value1` int(5) DEFAULT '0',
   `value2` int(5) DEFAULT '0',
   `value3` int(5) DEFAULT '0',
   `value4` int(5) DEFAULT '0',
   `user_id` bigint(20) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_apps_flyer_conversion_data` (
   `user_id` bigint(20) NOT NULL,
   `media_source` varchar(100) DEFAULT NULL,
   `campaign` varchar(100) DEFAULT NULL,
   `campaign_id` varchar(100) DEFAULT NULL,
   `adgroup` varchar(100) DEFAULT NULL,
   `adgroup_id` varchar(100) DEFAULT NULL,
   `conversion_data` text,
   PRIMARY KEY (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_activity_pop_panel` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '角色ID',
  `activity_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '活动ID',
  `enter_time` BIGINT(20) UNSIGNED NOT NULL COMMENT '参与活动时间',
  `related_id` BIGINT(20) NOT NULL COMMENT '关联ID',
  `pop_day_times` INT(11) DEFAULT '0' COMMENT '固定一天弹一次,这个字段记录弹出的天数',
  `pop_last_time` BIGINT(20) DEFAULT '0' COMMENT '最后一次弹出的时间',
  `type` INT(11) NULL DEFAULT 0 COMMENT '弹板类型',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_uid_aid_rid` (`user_id`,`activity_id`,`related_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_alliance_like` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `alli_user_id` bigint(20) DEFAULT NULL,
   `like_time` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `group_purchasing_server_like` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `svr_user_id` bigint(20) DEFAULT NULL,
   `like_time` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `titan_equip` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `titan_type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `gid` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `titan_equip_part` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `titan_type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `gid` int(11) DEFAULT '0',
  `equip_gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `titan_equip_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `titan_type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `gid` int(11) DEFAULT '0',
  `equip_gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_update_version_activity` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '角色ID',
  `activity_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '活动ID',
  `enter_time` BIGINT(20) UNSIGNED NOT NULL COMMENT '参与活动时间',
  `version_info` VARCHAR(200) DEFAULT NULL COMMENT '领奖时的版本信息',
  `reward_time` BIGINT(20) DEFAULT '0' COMMENT '领奖时间',
  `reward_state` INT(11) NOT NULL DEFAULT '0' COMMENT '0:未领奖;1:已领奖',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uid` (`user_id`,`activity_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `aid` (`activity_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_update_version_act_reward` (
  `id`          BIGINT(20)     NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT(20)     NOT NULL,
  `sender`      BIGINT(20)     NOT NULL,
  `receiver`    BIGINT(20)     NOT NULL,
  `mail_type`   INT(5)         NOT NULL,
  `send_time`   INT(10)        NOT NULL DEFAULT '0',
  `title`       BIGINT(20)              DEFAULT '0',
  `content`     BIGINT(20)              DEFAULT '0',
  `reward`      VARCHAR(1000)           DEFAULT NULL,
  `activity_id` BIGINT(20)     NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_mini_game` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `lv_star` varchar(2000) DEFAULT NULL,
  `game_type` int(11) DEFAULT '0',
  `reward_task` varchar(500) DEFAULT '',
  `fight_lv_id` int(11) DEFAULT 0,
  `fight_time` int(11) DEFAULT 0,
  `game_key` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_mine_game_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `uid` bigint(20) unsigned NOT NULL,
  `date_id` int(10) unsigned NOT NULL,
  `last_time` int(10) unsigned NOT NULL,
  `city_level` int(10) unsigned NOT NULL,
  `lv_id` int(10) unsigned NOT NULL,
  `victory` tinyint(4) unsigned NOT NULL,
  `star` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_three_kingdom` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `alli_id` bigint(20) DEFAULT '0',
  `alli_str` varchar(1000) DEFAULT NULL,
  `notice_type` int(5) DEFAULT '0',
  `rank` int(5) DEFAULT '0',
  `name` varchar(1000) DEFAULT NULL,
  `alli_name` varchar(1000) DEFAULT NULL,
  `a_list` longtext,
  `score1` int(11) DEFAULT '0',
  `att_count1` int(11) DEFAULT '0',
  `lost_power1` bigint(20) DEFAULT '0',
  `power1` bigint(20) DEFAULT '0',
  `score2` int(11) DEFAULT '0',
  `att_count2` int(11) DEFAULT '0',
  `lost_power2` bigint(20) DEFAULT '0',
  `power2` bigint(20) DEFAULT '0',
  `ext` varchar(4000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_unique` (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `three_kingdom_inspire_user` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `act_id` bigint(20) DEFAULT NULL,
   `alli_id` bigint(20) DEFAULT NULL,
   `count` int(11) DEFAULT NULL COMMENT '当前布阵阶段增幅次数',
   `total` int(11) DEFAULT NULL COMMENT '总消耗',
   `last_time` bigint(20) DEFAULT '0' COMMENT '上一次操作的时间，用于刷新count和destroy_count',
   `destroy_count` int(11) DEFAULT '0' COMMENT '当前布阵阶段破坏锤数量',
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act_alli` (`act_id`,`alli_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
 
CREATE TABLE `three_kingdom_war_item` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT NULL,
   `count` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;


 CREATE TABLE `three_kingdom_war_shop` (
  `user_id` bigint(20) NOT NULL,
  `shop_items` varchar(50) NOT NULL,
  `refresh_count` int(11) DEFAULT '0',
  `last_refresh_time` int(11) DEFAULT '0',
  `coin` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `tk_war_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `tk_war_user_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `score` int(11) NOT NULL DEFAULT '0',
  `status` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_tk_war_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `act_status` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `alliance_score` int(11) DEFAULT '0',
  `hunt_treasure_coin` int(11) DEFAULT '0',
  `payment_coin` int(11) DEFAULT '0',
  `inspire_coin` int(11) DEFAULT '0',
  `item_buy_coin` int(11) DEFAULT '0',
  `shop_refresh_coin` int(11) DEFAULT '0',
  `attack_item` int(11) DEFAULT '0',
  `defend_item` int(11) DEFAULT '0',
  `compose_item` int(11) DEFAULT '0',
  `defend_item_score` int(11) DEFAULT '0',
  `inspire_score` int(11) DEFAULT '0',
  `spy_score` int(11) DEFAULT '0',
  `attack_item_score` int(11) DEFAULT '0',
  `attack_break_item_score` int(11) DEFAULT '0',
  `kill_score` int(11) DEFAULT '0',
  `buy_lucky_coin` int(11) DEFAULT '0',
  `refresh_lucky_coin` int(11) DEFAULT '0',
  `buy_gold_coin` int(11) DEFAULT '0',
  `refresh_gold_coin` int(11) DEFAULT '0',
  `break_num` int(11) DEFAULT '0',
  `be_break_num` int(11) DEFAULT '0',
  `turn_node_score` INT(11) NULL DEFAULT 0,
  `open_dice_score` INT(11) NULL DEFAULT 0,
  `refresh_dice_score` INT(11) NULL DEFAULT 0,
  `inspire_num` INT(11) NULL DEFAULT 0,
  `hunt_treasure_get_stams_num` INT(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_hunt_treasure_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `item_datas` varchar(4096) NOT NULL DEFAULT '',
  `exchange_datas` varchar(4096) NOT NULL DEFAULT '',
  `exchange_num` int(11) NOT NULL DEFAULT '0',
  `is_open` int(11) NOT NULL DEFAULT '0',
  `key_num` int(11) NOT NULL DEFAULT '0',
  `buied_num` int(11) DEFAULT '0',
  `is_send_all` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB AUTO_INCREMENT=325 DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_dock` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT '0',
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_accl_line_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `task_ids` varchar(4000) DEFAULT NULL,
  `states` varchar(1000) DEFAULT NULL,
  `lvl_rwds` varchar(256) DEFAULT NULL,
  `star_num` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_accl_task_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `tasks` varchar(4000) DEFAULT NULL,
  `last_login_day` int(11) DEFAULT NULL,
  `cur_stage` int(11) DEFAULT '1',
  `last_stage` int(11) DEFAULT '1',
  `start` int(11) DEFAULT '0',
  `end` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `actid_idx` (`act_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_act_collection_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `enter_time` bigint(20) NOT NULL,
  `sub_start_time` varchar(1024) DEFAULT NULL,
  `sub_act_data` varchar(1024) DEFAULT NULL,
  `sub_end_time` varchar(1024) DEFAULT NULL,
  `end_time` int(11) DEFAULT NULL,
  `final_rwd_state` int(11) DEFAULT NULL,
  `last_pop_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `actid_idx` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `user_ac_cumu_login_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL COMMENT '第一次参与活动时间',
  `buy_status` int(11) DEFAULT '0',
  `take_free_reward_status` int(11) DEFAULT '0',
  `take_paid_reward_status` int(11) DEFAULT '0',
  `cumu_days` int(11) DEFAULT '0',
  `free_cumu_days` int(11) DEFAULT '0',
  `free_login_time` int(11) DEFAULT '0',
  `paied_login_time` int(11) DEFAULT '0',
  `start` int(11) DEFAULT '0',
  `end` int(11) DEFAULT '0',
  `can_buy_end` int(11) DEFAULT '0',
  `take_free_end` int(11) DEFAULT '0',
  `can_take_paid_rwd_end` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `mail_act_collection` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='活动合集未领奖励补发邮件';

CREATE TABLE `mail_accl_auto_take_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_inspire_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `timestamp` int(11) DEFAULT NULL,
  `alli_name` varchar(100) DEFAULT NULL,
  `user_name` varchar(100) DEFAULT NULL,
  `inspire_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_alli_id` (`act_id`,`timestamp`,`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `hero_super_attri_crystal_supply` (
  `id`            BIGINT(20)        NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT(20)        NOT NULL,
  `hero_gids`     VARCHAR(255)  DEFAULT NULL COMMENT '补发道具的英雄',
  `item_gid_num`  VARCHAR(255)  DEFAULT NULL COMMENT '补发道具的数量',
  `create_time`   BIGINT(20)    DEFAULT NULL COMMENT '补发时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8 COMMENT='超凡属性道具补发情况';


CREATE TABLE `mail_hero_super_attri_crystal` (
  `id`            BIGINT(20)        NOT NULL,
  `user_id`       BIGINT(20)        NOT NULL,
  `sender`        BIGINT(20)    DEFAULT NULL,
  `receiver`      BIGINT(20)    DEFAULT NULL,
  `mail_type`     INT(11)       DEFAULT NULL,
  `send_time`     INT(11)       DEFAULT NULL,
  `title`         BIGINT(20)        NOT NULL DEFAULT '0',
  `content`       BIGINT(20)        NOT NULL DEFAULT '0',
  `reward`        VARCHAR(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_catch_fish_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
  `fish_map` int(11) DEFAULT '0' COMMENT '渔网类型：0普通网，1高级网',
  `score` int(11) DEFAULT '0' COMMENT '捕鱼积分',
  `score_time` bigint(20) DEFAULT '0' COMMENT '积分更新时间',
  `fish_collection` varchar(2000) DEFAULT NULL COMMENT '图鉴',
  `achieve` varchar(2000) DEFAULT NULL COMMENT '成就',
  `achieve_reward` varchar(2000) DEFAULT NULL COMMENT '成就领奖',
  `catch_exp` int(11) DEFAULT '0' COMMENT '捕鱼经验',
  `catch_level` int(11) DEFAULT '0' COMMENT '捕鱼等级',
  `catch_level_reward` varchar(200) DEFAULT NULL COMMENT '捕鱼等级领奖状态',
  `fish` varchar(2000) DEFAULT NULL COMMENT '捕鱼记录，用作保底',
  `catch_fish_count` int(11) DEFAULT '0' COMMENT '捕鱼次数',
  `catch_cnt_total` varchar(100) DEFAULT NULL COMMENT '抽到保底时的次数',
  `steal_map` int(11) DEFAULT '0' COMMENT '偷鱼的捞网剩余数量',
  `steal_fish` varchar(2000) DEFAULT NULL COMMENT '偷鱼的记录',
  `tips` varchar(2000) DEFAULT NULL COMMENT '红点提示',
  `steal_refresh` int(11) DEFAULT '0' COMMENT '偷鱼每日的刷新次数',
  `steal_refresh_time` bigint(20) DEFAULT '0' COMMENT '偷鱼每日刷新重置时间',
  `daily_first_login` bigint(20) DEFAULT '0' COMMENT '每日首次登录时间',
  `steal_target` varchar(200) DEFAULT NULL COMMENT '偷鱼榜单上的玩家ID(同一服务器分组)',
  `mail_type` varchar(100) DEFAULT '0' COMMENT '发邮件标记',
  `guide` varchar(100) DEFAULT NULL COMMENT '活动内的引导(按类型逗号分隔)',
  `finish_new_tips` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_aid` (`user_id`,`activity_id`) USING BTREE,
  KEY `idx_act_score` (`activity_id`,`score`)
) ENGINE=InnoDB AUTO_INCREMENT=1736 DEFAULT CHARSET=utf8 COMMENT='捕鱼活动';

CREATE TABLE `user_catch_fish_act_steal` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
  `steal_user_id` bigint(20) DEFAULT '0' COMMENT '偷鱼的玩家',
  `steal_name` varchar(200) DEFAULT NULL COMMENT '偷鱼玩家的角色名',
  `steal_alli_short_name` varchar(200) DEFAULT NULL COMMENT '偷鱼玩家的联盟缩写名',
  `steal_alli_name` varchar(200) DEFAULT NULL COMMENT '偷鱼玩家的联盟',
  `steal_server_id` int(11) DEFAULT '0' COMMENT '偷鱼玩家的服务器',
  `score` int(11) DEFAULT '0' COMMENT '被偷的积分',
  `fish_num` int(11) DEFAULT '0' COMMENT '被偷鱼的数量',
  `steal_time` bigint(20) DEFAULT '0' COMMENT '被偷鱼的时间',
  PRIMARY KEY (`id`),
  KEY `idx_u_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1421 DEFAULT CHARSET=utf8 COMMENT='捕鱼活动被偷鱼的记录';

CREATE TABLE `mail_catch_fish_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `send_time` int(10) NOT NULL DEFAULT '0',
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8249426 DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_user_shop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT NULL,
  `buy_count` varchar(500) DEFAULT NULL,
  `page_show` varchar(50) DEFAULT NULL,
  `stage_status` varchar(200) DEFAULT NULL,
  `floor` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_user_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `page_reward` varchar(50) DEFAULT NULL,
  `tasks` varchar(2000) DEFAULT NULL,
  `task_reward` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_build_activity` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `notice_type` int(5) DEFAULT '0',
  `rank_index` int(11) DEFAULT '0',
  `title_text` varchar(100) DEFAULT NULL,
  `content_text` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_user_build_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `token` varchar(50) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `log_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_token` (`user_id`,`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_platform_bind` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `user_token` text,
  `bind_channel` varchar(255) DEFAULT '',
  `channel_user_id` varchar(1000) DEFAULT '',
  `public_key_url` text,
  `bundle_id` text,
  `log_str` TEXT NULL DEFAULT NULL,
  `log_time` bigint(20) NOT NULL DEFAULT '0',
  `log_date` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `space_war_hospital` (
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `dead_map` varchar(2000) DEFAULT NULL,
  `rewarded` tinyint(4) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='时空医院';

create table `hero_super_attri_log` (
`id` bigint NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0',
`hero_gid` int NOT NULL DEFAULT '0' COMMENT '英雄的gid',
`type` int NOT NULL DEFAULT '0' COMMENT '1表示重塑 2表示自选',
`cur_attr` varchar(200) NOT NULL DEFAULT '' COMMENT '当前每条属性在xml配置中的id',
`before_change_attr` varchar(200) NOT NULL DEFAULT '' COMMENT '重塑前每条属性在xml配置中的id',
`after_change_attr` varchar(200) NOT NULL DEFAULT '' COMMENT '重塑后每条属性在xml配置中的id',
`log_time` int NOT NULL DEFAULT '0' COMMENT '操作时间',
PRIMARY KEY(`id`),
KEY (`user_id`) USING BTREE
) DEFAULT CHARSET=utf8;

CREATE TABLE `user_anni_cake_act_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `level` int(11) NOT NULL DEFAULT '0',
  `count` int(11) NOT NULL DEFAULT '0',
  `tasks` varchar(200) DEFAULT NULL,
  `status` varchar(200) DEFAULT NULL,
  `extra_reward` tinyint(4) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='周年蛋糕活动, 用户数据';

CREATE TABLE `user_fourth_anniversary` (
  `id`              BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`         BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `activity_id`     BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `enter_time`      BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `share_annals`    INT(11)                       DEFAULT '0' COMMENT '0:未分享,1:已领取分享奖励',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fourth_anniversary_annals` (
  `id`              BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`         BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `activity_id`     BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `repo_id`         INT(11)                       DEFAULT '0' COMMENT '报告条目的类型ID',
  `text_id_suffix`  VARCHAR(20)                   DEFAULT NULL COMMENT '文本ID的后缀',
  `v0`              VARCHAR(100)                   DEFAULT NULL,
  `v1`              VARCHAR(100)                   DEFAULT NULL,
  `v2`              VARCHAR(100)                   DEFAULT NULL,
  `v3`              VARCHAR(100)                   DEFAULT NULL,
  `v4`              VARCHAR(100)                   DEFAULT NULL,
  `v5`              VARCHAR(100)                  DEFAULT NULL,
  `ext`             VARCHAR(100)                  DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`user_id`,`activity_id`,`repo_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fourth_anniversary_bp` (
  `id`                  BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`             BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `activity_id`         BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `enter_time`          BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `score`               INT(11)                       DEFAULT '0'   COMMENT 'BP积分',
  `level`               INT(11)                       DEFAULT '0'   COMMENT 'BP等级',
  `unlock_senior`       INT(11)                       DEFAULT '0'   COMMENT '1:解锁高级奖励',
  `layers`              VARCHAR(500)                  DEFAULT NULL  COMMENT '已领奖的层级',
  `layers_senior`       VARCHAR(500)                  DEFAULT NULL  COMMENT '已领高级奖励的层级',
  `tips`                VARCHAR(100)                  DEFAULT '0'   COMMENT '红点提示',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fourth_anniversary_bp_task` (
  `id`                  BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`             BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `activity_id`         BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `task_id`             INT(11)                       DEFAULT '0'   COMMENT '任务ID',
  `count`               INT(11)                       DEFAULT '0'   COMMENT '任务进度',
  `update_count_time`   INT(11)                       DEFAULT '0'   COMMENT '更新任务进度的时间',
  `finish_count`        INT(11)                       DEFAULT '0'   COMMENT '完成次数',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`user_id`,`activity_id`,`task_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_monopoly_act_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `score` int(11) NOT NULL DEFAULT '0',
  `turn` int(11) NOT NULL DEFAULT '0',
  `node_id` int(11) NOT NULL DEFAULT '0',
  `hits` varchar(200) DEFAULT NULL,
  `tasks` varchar(200) DEFAULT NULL,
  `status` varchar(200) DEFAULT NULL,
  `buff` varchar(200) DEFAULT NULL,
  `stage_status` varchar(200) DEFAULT NULL,
  `finish_new_tips` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE,
  KEY `act` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='大富翁活动, 用户数据';


CREATE TABLE `monopoly_act_info` (
  `act_id` bigint(20) NOT NULL DEFAULT '0',
  `settle_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='大富翁活动数据';

CREATE TABLE `mail_monopoly` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `notice_type` int(5) DEFAULT '0',
  `title_text` varchar(100) DEFAULT NULL,
  `content_text` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_catch_fish_act_history` (
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `fish_collection` VARCHAR(5000) DEFAULT NULL COMMENT '历史图鉴',
  PRIMARY KEY (`user_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8 COMMENT='捕鱼活动历史记录';

CREATE TABLE `user_webpay_bonus_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `paid` varchar(500) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `payment_exception_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `order_user` varchar(100) DEFAULT NULL,
  `source_order_id` varchar(1000) DEFAULT NULL,
  `timestamp` bigint(20) DEFAULT NULL,
  `purchase_time` bigint(20) DEFAULT NULL,
  `exception_type` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `source_order_id` (`source_order_id`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_titan_ad` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `state` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_maincity_bp_act_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `paid` tinyint(4) NOT NULL DEFAULT '0',
  `normal_reward_level` int(11) NOT NULL DEFAULT '0',
  `paid_reward_level` int(11) NOT NULL DEFAULT '0',
  `settle_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_maincity_bp` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `title_text` varchar(100) DEFAULT NULL,
  `content_text` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_popularity` (
  `user_id` bigint(20) unsigned NOT NULL,
  `cur_popularity` int(11) unsigned NOT NULL DEFAULT '0' COMMENT '当前声望值对应月度声望',
  `max_popularity` int(11) unsigned NOT NULL DEFAULT '0' COMMENT '年度累计声望值',
  `last_month_clear_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '上次月度声望重置时间',
  `last_year_clear_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '上次年度声望重置时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_popularity` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `alliance_id` bigint(255) DEFAULT NULL,
  `alliance_short_name` varchar(255) NOT NULL DEFAULT '',
  `alliance_full_name` varchar(255) NOT NULL DEFAULT '',
  `month` int(11) DEFAULT NULL,
  `season_id` INT(11) DEFAULT 0 NULL COMMENT '赛季id',
  `popularity` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `popularity_change_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `time` bigint(20) DEFAULT NULL,
  `type` int(11) DEFAULT NULL,
  `source` int(11) DEFAULT NULL,
  `month_popularity` int(11) DEFAULT NULL,
  `year_popularity` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`),
  KEY `alliance` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_collect_hero_act`
(
    `id`           BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
    `user_id`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
    `activity_id`  BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `enter_time`   BIGINT(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
    `end_time`     INT(11)             DEFAULT '0' COMMENT '活动结束时间',
    `complete`     VARCHAR(100)        DEFAULT NULL COMMENT '已完成的分组',
    `group_reward` VARCHAR(100)        DEFAULT NULL COMMENT '已领取的奖励',
    `reward`       VARCHAR(100)        DEFAULT NULL COMMENT '收集所有副官后的奖励、完成所有计划后的奖励',
    `mail`         TINYINT(4)          DEFAULT '0' COMMENT '是否补发奖励',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_aid` (`user_id`, `activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='特别行动';

CREATE TABLE `user_collect_hero_act_task`
(
    `id`          BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) UNSIGNED NOT NULL DEFAULT '0',
    `activity_id` BIGINT(20) UNSIGNED NOT NULL DEFAULT '0',
    `task_id`     INT(11)             NOT NULL DEFAULT '0' COMMENT '任务ID',
    `progress`    VARCHAR(200)                 DEFAULT NULL COMMENT '任务进度',
    `reward`      VARCHAR(200)                 DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `unique` (`user_id`, `activity_id`, `task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='特别行动-任务';

CREATE TABLE `mail_collect_hero_act`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL,
    `sender`      BIGINT(20) NOT NULL,
    `receiver`    BIGINT(20) NOT NULL,
    `mail_type`   INT(5)     NOT NULL,
    `send_time`   INT(10)    NOT NULL DEFAULT '0',
    `title`       BIGINT(20)          DEFAULT '0',
    `content`     BIGINT(20)          DEFAULT '0',
    `reward`      VARCHAR(1000)       DEFAULT NULL,
    `activity_id` BIGINT(20) NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='特别行动-补发奖励';

CREATE TABLE `alliance_popularity_history_reward_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `time` bigint(20) DEFAULT NULL,
  `month_popularity` int(11) DEFAULT NULL,
  `season_id` INT(11) NULL COMMENT '赛季ID',
  `season_popularity` INT(11) NULL COMMENT '赛季声望',
  `stage` INT(11) NULL COMMENT '发奖阶段',
  `buff_gid` INT(11) NULL COMMENT '联盟buff',
  PRIMARY KEY (`id`),
  KEY `alliance` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_pop_panel_suit_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` bigint(20) unsigned NOT NULL COMMENT '角色ID',
  `activity_id` bigint(20) unsigned NOT NULL COMMENT '活动ID',
  `enter_time` bigint(20) unsigned NOT NULL COMMENT '参与活动时间',
  `suit_parts` varchar(200) DEFAULT NULL COMMENT '套装部件gid',
  `pop_time` bigint(20) DEFAULT NULL COMMENT '弹板弹出时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_uid_aid` (`user_id`,`activity_id`)
) ENGINE=InnoDB AUTO_INCREMENT=211 DEFAULT CHARSET=utf8;

CREATE TABLE `code_device` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `gift_code` varchar(100) DEFAULT NULL,
  `device_id` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `gift_code` (`gift_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='礼包码检查是否同设备领取';

CREATE TABLE `user_popularity_new` (
    `id`      BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT(20) UNSIGNED NOT NULL,
    `year_id` INT(11) UNSIGNED    NOT NULL DEFAULT '0',
    `cd`      BIGINT(20) UNSIGNED          DEFAULT '0',
    `mth1`    INT(11) UNSIGNED             DEFAULT '0',
    `mth2`    INT(11) UNSIGNED             DEFAULT '0',
    `mth3`    INT(11) UNSIGNED             DEFAULT '0',
    `mth4`    INT(11) UNSIGNED             DEFAULT '0',
    `mth5`    INT(11) UNSIGNED             DEFAULT '0',
    `mth6`    INT(11) UNSIGNED             DEFAULT '0',
    `mth7`    INT(11) UNSIGNED             DEFAULT '0',
    `mth8`    INT(11) UNSIGNED             DEFAULT '0',
    `mth9`    INT(11) UNSIGNED             DEFAULT '0',
    `mth10`   INT(11) UNSIGNED             DEFAULT '0',
    `mth11`   INT(11) UNSIGNED             DEFAULT '0',
    `mth12`   INT(11) UNSIGNED             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_year_id` (`year_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `alliance_popularity` (
    `id`          BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `alliance_id` BIGINT(20) UNSIGNED NOT NULL DEFAULT '0' COMMENT '联盟id',
    `year_id`     INT(11) UNSIGNED    NOT NULL DEFAULT '0' COMMENT '当前年份',
    `mth1`        INT(11) UNSIGNED             DEFAULT '0',
    `mth2`        INT(11) UNSIGNED             DEFAULT '0',
    `mth3`        INT(11) UNSIGNED             DEFAULT '0',
    `mth4`        INT(11) UNSIGNED             DEFAULT '0',
    `mth5`        INT(11) UNSIGNED             DEFAULT '0',
    `mth6`        INT(11) UNSIGNED             DEFAULT '0',
    `mth7`        INT(11) UNSIGNED             DEFAULT '0',
    `mth8`        INT(11) UNSIGNED             DEFAULT '0',
    `mth9`        INT(11) UNSIGNED             DEFAULT '0',
    `mth10`       INT(11) UNSIGNED             DEFAULT '0',
    `mth11`       INT(11) UNSIGNED             DEFAULT '0',
    `mth12`       INT(11) UNSIGNED             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_alli_id` (`alliance_id`),
    KEY `idx_year_id` (`year_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `user_popularity_reward` (
    `id`        BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id`   BIGINT(20) UNSIGNED NOT NULL,
    `year_id`   INT(11) UNSIGNED             DEFAULT '0',
    `season_id` INT(11) UNSIGNED    NOT NULL DEFAULT '0',
    `stage`     VARCHAR(200)                 DEFAULT NULL COMMENT '已发放的阶段奖励',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_season_id` (`year_id`, `season_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `alliance_popularity_reward` (
    `id`          BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `alliance_id` BIGINT(20) UNSIGNED NOT NULL,
    `year_id`     INT(11) UNSIGNED             DEFAULT '0',
    `season_id`   INT(11) UNSIGNED    NOT NULL DEFAULT '0',
    `stage`       VARCHAR(200)                 DEFAULT NULL COMMENT '已发放的阶段奖励',
    PRIMARY KEY (`id`),
    KEY `idx_alli_id` (`alliance_id`),
    KEY `idx_season_id` (`year_id`, `season_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `alliance_ext` (
    `id`                     BIGINT(20) NOT NULL,
    `send_popu_first_reward` TINYINT(4) DEFAULT '0' COMMENT '1:赛季声望上线补发奖励',
    PRIMARY KEY (`id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `fighter` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `number` int(11) NOT NULL,
  `name` varchar(100) DEFAULT '',
  `gid` int(11) NOT NULL,
  `status` int(11) NOT NULL,
  `level` int(11) NOT NULL,
  `xp` int(11) NOT NULL,
  `advance` int(11) DEFAULT '0',
  `advance_num` int(11) DEFAULT '0',
  `last_reset_time` bigint(20) DEFAULT '0',
  `next_name_reset_time` int(11) DEFAULT 0 NULL,
  `troop_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `fighter_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) NOT NULL,
  `level` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_first_join` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `joined_f1` tinyint(4) DEFAULT '0',
  `joined_f2` tinyint(4) DEFAULT '0',
  `joined_f3` tinyint(4) DEFAULT '0',
  `stage_reward1` tinyint(4) DEFAULT '0',
  `stage_reward2` tinyint(4) DEFAULT '0',
  `stage_reward3` tinyint(4) DEFAULT '0',
  `stage_reward4` tinyint(4) DEFAULT NULL,
  `stage_reward5` tinyint(4) DEFAULT NULL,
  `stage_reward6` tinyint(4) DEFAULT NULL,
  `stage_reward7` tinyint(4) DEFAULT NULL,
  `stage_reward8` tinyint(4) DEFAULT NULL,
  `stage_reward9` tinyint(4) DEFAULT NULL,
  `map_super_user_end_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_royalwar` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `category` int(11) DEFAULT '0',
  `status` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `up_state` int(10) DEFAULT '0',
  `user_score` bigint(20) NOT NULL DEFAULT '0',
  `rank` int(10) NOT NULL DEFAULT '0',
  `up_limit` int(10) NOT NULL DEFAULT '0',
  `up_score` bigint(20) DEFAULT '0',
  `v2` varchar(1000) DEFAULT '',
  `v3` varchar(1000) DEFAULT '',
  `v1` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_user_pay_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `score` int(11) NOT NULL DEFAULT '0',
  `status` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_item_buy` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `item_buy` varchar(200) DEFAULT NULL,
  `item_use` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `war_id` (`war_id`)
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

CREATE TABLE `user_new_mini_game` (
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `finished_task` varchar(1000) DEFAULT '',
  `passed_task` varchar(1000) DEFAULT '',
  `rewarded_task` varchar(1000) DEFAULT '',
  `tips` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_incity_war_activity_level_reward`
(
    `id`          bigint(20) NOT NULL,
    `user_id`     bigint(20) NOT NULL,
    `sender`      bigint(20) NOT NULL,
    `receiver`    bigint(20) NOT NULL,
    `mail_type`   int(5)     NOT NULL,
    `title`       bigint(20) NOT NULL DEFAULT '0',
    `content`     bigint(20) NOT NULL DEFAULT '0',
    `reward`      varchar(1000)       DEFAULT NULL,
    `send_time`   bigint(20)          DEFAULT NULL,
    `activity_id` bigint(20)          DEFAULT '0' COMMENT '活动id',
    PRIMARY KEY (`id`),
    KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

CREATE TABLE `user_community_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `last_pop_time` bigint(20) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0' COMMENT '领奖时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `legend_war_item_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `item_buy` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_device` (
  `user_id` bigint(20) NOT NULL,
  `register_device` varchar(2000) DEFAULT NULL,
  `current_device` varchar(2000) DEFAULT NULL,
  `last_time` bigint(20) DEFAULT '0',
  `trust` tinyint(1) DEFAULT '0',
  `trust_device` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_device_pool` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `trust_device` varchar(2000) DEFAULT NULL,
  `trust_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `user_device_xp` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `device_id` varchar(2000) DEFAULT NULL,
  `xp` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_device_xp_troop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `device_id` varchar(2000) DEFAULT NULL,
  `troop_id` bigint(20) NOT NULL DEFAULT '0',
  `xp` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_city_code` (
  `user_id` bigint(20) NOT NULL,
  `register_city_code` varchar(500) DEFAULT NULL,
  `register_city` varchar(500) DEFAULT NULL,
  `current_city_code` varchar(500) DEFAULT NULL,
  `current_city` varchar(500) DEFAULT NULL,
  `current_ip` varchar(500) DEFAULT NULL,
  `last_time` bigint(20) DEFAULT '0',
  `trust_city_code` varchar(500) DEFAULT NULL,
  `trust_city` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_city_code_pool` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `trust_city_code` varchar(500) DEFAULT NULL,
  `trust_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `user_city_code_xp` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `city_code` varchar(500) DEFAULT NULL,
  `xp` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_city_code_xp_troop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `city_code` varchar(500) DEFAULT NULL,
  `troop_id` bigint(20) NOT NULL DEFAULT '0',
  `xp` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_carnival_building` (
  `alliance_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT '0',
  `node_id` int(11) DEFAULT '0',
  `demolished` tinyint(4) DEFAULT '0',
  `battle_id` bigint(20) DEFAULT '0',
  `last_attacker` bigint(20) NOT NULL DEFAULT '0',
  `expired_time` INT(11) NOT NULL DEFAULT 0,
  `score` INT(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_expire_notification_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `achieve_info` varchar(500) DEFAULT NULL,
  `times_info` varchar(500) DEFAULT NULL,
  `count_info` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_jail_break_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `create_time` bigint(20) DEFAULT NULL,
  `source_order_id` varchar(200) DEFAULT NULL,
  `game_order_id` varchar(1000) DEFAULT NULL,
  `receipt` text,
  `product_id` varchar(45) DEFAULT NULL,
  `server_id` int(11) DEFAULT '0',
  `uuid_str` varchar(32) DEFAULT '',
  `sync_state` tinyint(4) DEFAULT '0',
  `original_purchase_date` varchar(100) DEFAULT '',
  `quantity` varchar(100) DEFAULT '',
  `original_purchase_date_pst` varchar(100) DEFAULT '',
  `purchase_date_ms` varchar(100) DEFAULT '',
  `purchase_date` varchar(100) DEFAULT '',
  `original_transaction_id` varchar(100) DEFAULT '',
  `in_app_ownership_type` varchar(100) DEFAULT '',
  `unique_identifier` varchar(100) DEFAULT '',
  `original_purchase_date_ms` varchar(100) DEFAULT '',
  `transaction_id` varchar(100) DEFAULT '',
  `unique_vendor_identifier` varchar(100) DEFAULT '',
  `version_external_identifier` varchar(100) DEFAULT '',
  `item_id` varchar(100) DEFAULT '',
  `app_item_id` varchar(100) DEFAULT '',
  `purchase_date_pst` varchar(100) DEFAULT '',
  `bvrs` varchar(100) DEFAULT '',
  `is_trial_period` varchar(100) DEFAULT '',
  `bid` varchar(100) DEFAULT '',
  `is_in_intro_offer_period` varchar(100) DEFAULT '',
  `device_id` varchar(100) DEFAULT '',
  `uuid` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `soid` (`source_order_id`),
  KEY `uid` (`user_id`),
  KEY `game_order_id` (`game_order_id`(255)),
  KEY `server_id` (`server_id`),
  KEY `uuid_str` (`uuid_str`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_resource_deduct_records` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `timestamp` int(11) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `flame` int(11) DEFAULT '0',
  `mojo` int(11) DEFAULT '0',
  `food` int(11) DEFAULT '0',
  `food2` int(11) DEFAULT '0',
  `oil` int(11) DEFAULT '0',
  `oil2` int(11) DEFAULT '0',
  `iron` int(11) DEFAULT '0',
  `iron2` int(11) DEFAULT '0',
  `rareEarth` int(11) DEFAULT '0',
  `rareEarth2` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `timestamp` (`timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_accumulate_webpay_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `last_pay_amount` int(11) DEFAULT '0',
  `pay_amount` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_talent` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `levels` varchar(200) DEFAULT NULL,
  `complete` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_hero` (
  `user_id` bigint(20) NOT NULL,
  `hero_gid` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_challenge` (
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `finished_task` varchar(1000) DEFAULT '',
  `passed_task` varchar(1000) DEFAULT '',
  `rewarded_task` varchar(1000) DEFAULT '',
  `talent_point` int(11) DEFAULT '0',
  `group_rewarded` varchar(1000) DEFAULT '',
  `tips` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `simulator_user_log` (
  `id` bigint(20) NOT NULL,
  `log_time` int(11) DEFAULT NULL,
  `confirm_time` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `ip` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `time` (`log_time`,`confirm_time`),
  KEY `ip` (`ip`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_os_arch_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `state_idx` int(10) NOT NULL DEFAULT '0',
  `state_str` longtext,
  `state_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_surprisebox_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `open_gate` tinyint(4) DEFAULT NULL,
  `jump` tinyint(4) DEFAULT NULL,
  `status` varchar(500) DEFAULT NULL,
  `count` varchar(500) DEFAULT NULL,
  `finish` tinyint(4) DEFAULT NULL,
  `finish_time` bigint(20) DEFAULT NULL,
  `last_pop_time` bigint(20) DEFAULT 0 NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `surprise_box_mail` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_surprise_box_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` int(11) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `send_mail` tinyint(4) DEFAULT '0',
  `send_mail_time` int(11) DEFAULT '0',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_et_state`
(
    `activity_id`  bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `start_time`   bigint(20) NOT NULL DEFAULT '0' COMMENT '开始时间',
    `end_time`     bigint(20) NOT NULL DEFAULT '0' COMMENT '结束时间',
    `stage_map_id` varchar(200)        DEFAULT NULL,
    `mail_stage_reward` bigint(20)     DEFAULT '0' COMMENT '补发章节奖励的时间',
    PRIMARY KEY (`activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='ActivityType3048';

CREATE TABLE `user_et_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
  `curr_stage` int(11) DEFAULT '0' COMMENT '当前通关的最大章节',
  `stage_rewards` varchar(200) DEFAULT NULL,
  `item_effect` varchar(200) DEFAULT NULL COMMENT 'buff道具',
  `random_event_stage_mini` varchar(200) DEFAULT NULL COMMENT '随机事件已保底的章节',
  `stage_reward_time` bigint(20) DEFAULT '0' COMMENT '通关奖励补发标记',
  `action_power` int(11) DEFAULT '0',
  `start_recovery_time` int(11) DEFAULT '0',
  `preference` int(11) DEFAULT '-1',
  `challenge_count` INT(11) DEFAULT 0 NULL COMMENT '挑战次数',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_aid` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1363 DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_task`
(
    `id`              BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
    `user_id`         BIGINT(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
    `activity_id`     BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `enter_time`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
    `free_count_used` INT(11)             DEFAULT '0' COMMENT '已使用的免费次数',
    `buy_count_used`  INT(11)             DEFAULT '0' COMMENT '已使用的购买次数',
    `buy_count`       INT(11)             DEFAULT '0' COMMENT '已购买次数',
    `daily_refresh_time` BIGINT(11)       DEFAULT '0' COMMENT '每日刷新的时间',
    `refresh_count`   INT(11)             DEFAULT '0' COMMENT '已刷新次数',
    `refresh_time`    BIGINT(20)          DEFAULT '0' COMMENT '自动刷新时间',
    `ids`             VARCHAR(200)        DEFAULT NULL COMMENT '任务ID列表',
    `states`          VARCHAR(200)        DEFAULT NULL COMMENT '任务状态',
    `types`           VARCHAR(200)        DEFAULT NULL COMMENT '任务类型',
    `counts`          VARCHAR(200)        DEFAULT NULL COMMENT '任务进度值',
    `accept`          VARCHAR(200)        DEFAULT NULL COMMENT '任务接受时间',
    `history`         VARCHAR(1000)       DEFAULT NULL COMMENT '已经完成过的任务',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_aid` (`user_id`, `activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `user_et_army` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `soldier_map` varchar(1200) DEFAULT NULL,
  `wounded_map` varchar(1200) DEFAULT NULL,
  `start_cure_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_titan` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `titan_type` int(11) DEFAULT NULL,
  `config_gid` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`,`titan_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_warplane` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `config_gid` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_effect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `permanent` varchar(2000) DEFAULT NULL,
  `temporary` varchar(2000) DEFAULT NULL,
  `hero_skill` VARCHAR(2000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_map` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `map_status` varchar(100) DEFAULT NULL,
  `last_node_id` int(11) DEFAULT '-1',
  `last_map_id` int(11) DEFAULT '-1',
  `shops` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `mid` int(11) DEFAULT NULL,
  `stage_id` int(11) DEFAULT NULL,
  `node_id` int(11) DEFAULT NULL,
  `pass` tinyint(4) DEFAULT NULL,
  `bomb` tinyint(4) DEFAULT NULL,
  `type` int(11) DEFAULT NULL,
  `ori_soldier_map` varchar(2000) DEFAULT NULL,
  `effects` varchar(2000) DEFAULT NULL,
  `titan_config_gid` varchar(50) DEFAULT NULL,
  `warplane_config_gid` int(11) DEFAULT NULL,
  `shop` varchar(500) DEFAULT NULL,
  `sys_icon` bigint(20) DEFAULT NULL,
  `soldier_map` varchar(2000) DEFAULT NULL,
  `event_type` varchar(100) DEFAULT NULL,
  `reduce_item_count` int(11) DEFAULT '0',
  `star` int(11) DEFAULT '0',
  `show_power` INT(11) DEFAULT 0 NULL,
  `use_item` varchar(200) DEFAULT NULL,
  `challenged` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_activity_stage` (`user_id`,`activity_id`,`stage_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `stage_id` int(11) DEFAULT NULL,
  `node_id` int(11) DEFAULT NULL,
  `star` int(11) DEFAULT NULL,
  `win` tinyint(4) DEFAULT '-1',
  `atk_kill` int(11) DEFAULT NULL,
  `atk_dead` int(11) DEFAULT NULL,
  `atk_wound` int(11) DEFAULT NULL,
  `def_survive` int(11) DEFAULT NULL,
  `def_kill` int(11) DEFAULT NULL,
  `def_dead` int(11) DEFAULT NULL,
  `def_wound` int(11) DEFAULT NULL,
  `atk_survive` int(11) DEFAULT NULL,
  `item_id` int(11) DEFAULT NULL,
  `timestamp` int(11) DEFAULT NULL,
  `playback_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `act_id` (`activity_id`),
  KEY `user_id_act_id_index` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_et_activity_log`
(
    `id`                 BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`            BIGINT(20) NOT NULL DEFAULT '0',
    `uid`                BIGINT(20) NOT NULL DEFAULT '0',
    `date_id`            INT(11)             DEFAULT '0',
    `last_time`          INT(11)             DEFAULT '0',
    `city_level`         INT(11)             DEFAULT '0',
    `activity_id`        BIGINT(20)          DEFAULT '0',
    `refresh_task_count` INT(11)             DEFAULT '0',
    `upgrade_warplane`   INT(11)             DEFAULT '0',
    `upgrade_titan`      INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE,
    KEY `uid` (`uid`) USING BTREE,
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `operate_et_map_log`
(
    `id`              BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`         BIGINT(20) NOT NULL DEFAULT '0',
    `uid`             BIGINT(20) NOT NULL DEFAULT '0',
    `date_id`         INT(11)             DEFAULT '0',
    `last_time`       INT(11)             DEFAULT '0',
    `city_level`      INT(11)             DEFAULT '0',
    `activity_id`     BIGINT(20)          DEFAULT '0',
    `map_id`          INT(11)             DEFAULT '0',
    `node_item_count` VARCHAR(2000)       DEFAULT NULL,
    `kill_count`      INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE,
    KEY `uid` (`uid`) USING BTREE,
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `operate_et_task_log`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL DEFAULT '0',
    `uid`         BIGINT(20) NOT NULL DEFAULT '0',
    `date_id`     INT(11)             DEFAULT '0',
    `last_time`   INT(11)             DEFAULT '0',
    `city_level`  INT(11)             DEFAULT '0',
    `activity_id` BIGINT(20)          DEFAULT '0',
    `type`        VARCHAR(200)        DEFAULT NULL,
    `task_id`     INT(11)             DEFAULT '0',
    `star`        INT(11)             DEFAULT '0',
    `accept`      INT(11)             DEFAULT '0',
    `complete`    INT(11)             DEFAULT '0',
    `expire`      INT(11)             DEFAULT '0',
    `giveup`      INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE,
    KEY `uid` (`uid`) USING BTREE,
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;


CREATE TABLE `mail_et_stage_reward`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL,
    `sender`      BIGINT(20) NOT NULL,
    `receiver`    BIGINT(20) NOT NULL,
    `mail_type`   INT(5)     NOT NULL,
    `send_time`   INT(10)    NOT NULL DEFAULT '0',
    `title`       BIGINT(20)          DEFAULT '0',
    `content`     BIGINT(20)          DEFAULT '0',
    `reward`      VARCHAR(1000)       DEFAULT NULL,
    `activity_id` BIGINT(20) NOT NULL DEFAULT '0',
    `stage_id`    VARCHAR(100)        DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    KEY `user_id` (`user_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `user_et_battle_report`
(
    `id`            BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`       BIGINT(20) DEFAULT NULL,
    `activity_id`   BIGINT(20) DEFAULT NULL,
    `stage_id`      INT(11)    DEFAULT NULL,
    `node_id`       INT(11)    DEFAULT NULL,
    `is_win`        TINYINT(4) DEFAULT NULL,
    `timestamp`     INT(11)    DEFAULT NULL,
    `soldier_power` BIGINT(20) DEFAULT NULL,
    `soldier_pop`   BIGINT(20) DEFAULT NULL,
    `wounded_pop`   BIGINT(20) DEFAULT NULL,
    `lose_power`    BIGINT(20) DEFAULT NULL,
    `kill_pop`      BIGINT(20) DEFAULT NULL,
    `playback_id`   BIGINT(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `user_activity` (`user_id`, `activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `user_fifth_anniversary_give_flower_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `task_level` int(11) DEFAULT NULL,
  `task_num` int(11) DEFAULT NULL,
  `reward_level` varchar(500) DEFAULT NULL,
  `charm_reward_level` varchar(500) DEFAULT NULL,
  `finish_new_tips` varchar(500) DEFAULT NULL,
  `finish_charm_new_tips` varchar(500) DEFAULT NULL,
  `pay_count` varchar(500) DEFAULT NULL,
  `finish` tinyint(4) DEFAULT NULL,
  `enter` tinyint(4) DEFAULT NULL,
  `guide` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `fifth_anniversary_give_flower_mail` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(2000) NOT NULL COMMENT '邮件奖励',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `fifth_anniversary_give_flower_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL,
  `log_type` int(11) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `user_server_id` bigint(20) DEFAULT NULL,
  `give_user_id` bigint(20) DEFAULT NULL,
  `give_user_server_id` bigint(20) DEFAULT NULL,
  `effect_id` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `score` int(11) DEFAULT NULL,
  `give_time` bigint(20) DEFAULT NULL,
  `flower_rank` int(11) DEFAULT NULL,
  `give_flower_rank` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fifth_anniversary_bp` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `unlock_payment` tinyint(4) DEFAULT NULL,
  `refund` tinyint(4) DEFAULT NULL,
  `bp_status` varchar(500) DEFAULT NULL,
  `payment_bp_state` varchar(500) DEFAULT NULL,
  `current_day` int(11) DEFAULT NULL,
  `cost_sign_day` int(11) DEFAULT 0,
  `last_login_time` bigInt(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_hero_lottery_activity`
(
    `id`               BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
    `user_id`          BIGINT(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
    `activity_id`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `enter_time`       BIGINT(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
    `coin_day`         INT(11)             DEFAULT '0',
    `daily_reset_time` BIGINT(20)          DEFAULT '0' COMMENT '每日重置时间',
    `count`            INT(11)             DEFAULT '0' COMMENT '已抽奖次数',
    `stage`            VARCHAR(200)        DEFAULT NULL COMMENT '已领取的进度奖励',
    `coin`             INT(11)             DEFAULT '0' COMMENT '抽奖道具数量',
    `free_coin`        INT(11)             DEFAULT '0' COMMENT '免费次数',
    `jump`             INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_aid` (`user_id`, `activity_id`) USING BTREE,
    KEY `idx_act_score` (`activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='副官转盘活动';

CREATE TABLE `mail_hero_lottery_activity`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL,
    `sender`      BIGINT(20) NOT NULL,
    `receiver`    BIGINT(20) NOT NULL,
    `mail_type`   INT(5)     NOT NULL,
    `send_time`   INT(10)    NOT NULL DEFAULT '0',
    `title`       BIGINT(20)          DEFAULT '0',
    `content`     BIGINT(20)          DEFAULT '0',
    `reward`      VARCHAR(2000)       DEFAULT NULL,
    `activity_id` BIGINT(20) NOT NULL DEFAULT '0',
    `coin`        INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `user_id` (`user_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `user_uranium_wish_card`
(
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
  `end_time` bigint(20) DEFAULT '0' COMMENT '活动结束时间',
  `paid_time` bigint(20) DEFAULT '0' COMMENT '购买时间',
  `is_paid` tinyint(4) DEFAULT '0' COMMENT '购买许愿卡',
  `daily_count` int(11) DEFAULT '0' COMMENT '每日许愿次数',
  `daily_count_used` int(11) DEFAULT '0' COMMENT '已使用的每日许愿次数',
  `daily_reset_time` bigint(20) DEFAULT '0' COMMENT '每日重置时间',
  `extra_count` int(11) DEFAULT '0' COMMENT '额外许愿次数',
  `extra_count_used` int(11) DEFAULT '0' COMMENT '已使用的额外许愿次数',
  `item_count` int(11) DEFAULT '0' COMMENT '获得的铀矿总数量',
  `daily_times` varchar(200) DEFAULT NULL COMMENT '每日次数',
  `task_progress` varchar(200) DEFAULT NULL COMMENT '任务进度',
  `tips` varchar(200) DEFAULT NULL COMMENT '任务完成的提醒',
  `mail` tinyint(4) DEFAULT '0' COMMENT '补发标记',
  `mail_count` int(11) DEFAULT '0' COMMENT '补发的数量',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_aid` (`user_id`,`activity_id`) USING BTREE,
  KEY `idx_act_score` (`activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='铀矿许愿卡活动';

CREATE TABLE `mail_uranium_wish_card_reward`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL,
    `sender`      BIGINT(20) NOT NULL,
    `receiver`    BIGINT(20) NOT NULL,
    `mail_type`   INT(5)     NOT NULL,
    `send_time`   INT(10)    NOT NULL DEFAULT '0',
    `title`       BIGINT(20)          DEFAULT '0',
    `content`     BIGINT(20)          DEFAULT '0',
    `reward`      VARCHAR(1000)       DEFAULT NULL,
    `activity_id` BIGINT(20) NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;


CREATE TABLE `user_surprisebox_new_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `open_gate` tinyint(4) DEFAULT NULL,
  `jump` tinyint(4) DEFAULT NULL,
  `last_reward_time` bigint(20) DEFAULT NULL,
  `status` varchar(500) DEFAULT NULL,
  `count` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `surprise_box_new_mail` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `user_web_payment_monthly_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `web_login_reward` tinyint(4) DEFAULT NULL,
  `web_purchase_reward` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_invitation_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `current_point` int(10) DEFAULT NULL,
  `reward_point` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_invitation_record` (
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `invite_by_user_id` bigint(20) DEFAULT NULL,
  `processed` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `activity_processed` (`activity_id`,`processed`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_invitation_by_info` (
  `user_id` bigint(20) NOT NULL,
  `invite_by_user_code` varchar(100) DEFAULT NULL,
  `invite_by_user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_survival_war`
(
    `id`        bigint(20)    NOT NULL,
    `user_id`   bigint(20)    NOT NULL,
    `sender`    bigint(20)             DEFAULT NULL,
    `receiver`  bigint(20)             DEFAULT NULL,
    `mail_type` int(11)                DEFAULT NULL,
    `send_time` int(11)                DEFAULT NULL,
    `title`     bigint(20)    NOT NULL DEFAULT '0',
    `content`   bigint(20)    NOT NULL DEFAULT '0',
    `reward`    varchar(1000)          DEFAULT NULL,
    `cate`      int(11)                DEFAULT '0',
    `v1`        varchar(2000) NOT NULL DEFAULT '',
    `v2`        varchar(2000) NOT NULL DEFAULT '',
    `v3`        varchar(2000) NOT NULL DEFAULT '',
    `v4`        varchar(2000) NOT NULL DEFAULT '',
    `v5`        varchar(2000) NOT NULL DEFAULT '',
    `v6`        varchar(2000) NOT NULL DEFAULT '',
    `v7`        varchar(2000) NOT NULL DEFAULT '',
    `v8`        varchar(2000) NOT NULL DEFAULT '',
    `v9`        varchar(2000) NOT NULL DEFAULT '',
    `v10`       varchar(2000) NOT NULL DEFAULT '',
    PRIMARY KEY (`id`),
    KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

CREATE TABLE `operate_survival_war_log`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL DEFAULT '0',
    `uid`         BIGINT(20) NOT NULL DEFAULT '0',
    `date_id`     INT(11)    NOT NULL DEFAULT '0',
    `last_time`   INT(11)    NOT NULL DEFAULT '0',
    `city_level`  INT(11)    NOT NULL DEFAULT '0',
    `war_id`      BIGINT(20) NOT NULL DEFAULT '0',
    `activity_id` BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `round_id`    INT(11)    NOT NULL DEFAULT '0' COMMENT '轮次ID',
    `match_id`    INT(11)    NOT NULL DEFAULT '0' COMMENT '匹配时间',
    `type`        INT(11)    NOT NULL DEFAULT '0' COMMENT '日志类型',
    `gid`         INT(11)    NOT NULL DEFAULT '0' COMMENT '道具ID',
    `level`       INT(11)    NOT NULL DEFAULT '0' COMMENT '道具等级',
    `count`       INT(11)    NOT NULL DEFAULT '0' COMMENT '累计获得',
    `coin`        INT(11)    NOT NULL DEFAULT '0' COMMENT '活动代币',
    `mojo`        INT(11)    NOT NULL DEFAULT '0' COMMENT '金条',
    `aoz_coin`    INT(11)    NOT NULL DEFAULT '0' COMMENT 'AOZ代币',
    `free`        INT(11)    NOT NULL DEFAULT '0' COMMENT '免费购买次数',
    `cost`        INT(11)    NOT NULL DEFAULT '0' COMMENT '累计消耗',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE,
    KEY `uid` (`uid`) USING BTREE,
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='地格打点数据';

CREATE TABLE `survival_war_item`
(
    `id`      BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT(20) DEFAULT NULL,
    `gid`     INT(11)    DEFAULT NULL,
    `level`   INT(11)    DEFAULT NULL,
    `count`   INT(11)    DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `user` (`user_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `survival_war_item_buy`
(
    `id`       BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`  BIGINT(20)   DEFAULT NULL,
    `war_id`   BIGINT(20)   DEFAULT NULL,
    `activity_id` BIGINT(20) NOT NULL,
    `round_id`    INT(11)    NOT NULL,
    `item_buy` VARCHAR(200) DEFAULT NULL,
    `item_use` VARCHAR(200) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`),
    KEY `war_id` (`war_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `survival_war_user_inspire`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT,
    `activity_id` bigint(20) NOT NULL DEFAULT '0',
    `round_id`    int(11)    NOT NULL DEFAULT '0',
    `war_id`      bigint(20) NOT NULL DEFAULT '0',
    `alliance_id` bigint(20) NOT NULL DEFAULT '0',
    `user_id`     bigint(20) NOT NULL DEFAULT '0',
    `count`       int(11)    NOT NULL DEFAULT '0' COMMENT '鼓舞次数',
    `cost`        int(11)    NOT NULL DEFAULT '0' COMMENT '累计消耗代币',
    PRIMARY KEY (`id`),
    KEY `idx_aid` (`activity_id`, `round_id`, `alliance_id`, `user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT ='地格玩家鼓舞记录';

CREATE TABLE `survival_war_user_score`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT,
    `user_id`     bigint(20) NOT NULL,
    `activity_id` bigint(20)          DEFAULT '0',
    `season_id`   int(11)             DEFAULT '0' COMMENT '赛季',
    `round_id`    int(11)             DEFAULT '0' COMMENT '轮次',
    `war_id`      int(11)    NOT NULL DEFAULT '0',
    `coin`        int(11)    NOT NULL DEFAULT '0' COMMENT '支付累计积分',
    `stage`       varchar(100)        DEFAULT NULL COMMENT '奖励状态',
    `mail`        int(11)             DEFAULT '0' COMMENT '补发标记',
    `choose_time` int(11)             DEFAULT '0' COMMENT '调时标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_act` (`user_id`, `activity_id`, `round_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

CREATE TABLE `topic_survival_share`
(
    `id`    bigint(20) NOT NULL AUTO_INCREMENT,
    `sur_w` bigint(20)   DEFAULT NULL,
    `sur_a` varchar(100) DEFAULT NULL,
    `sur_s` bigint(20)   DEFAULT NULL,
    `sur_l` bigint(20)   DEFAULT NULL,
    `sur_r` int(11)      DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

CREATE TABLE `user_web_payment_lottery_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `current_purchase_score` int(11) DEFAULT NULL,
  `current_draw_score` int(11) DEFAULT NULL,
  `current_draw_count` int(11) DEFAULT NULL,
  `draw_count` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_lottery_record` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `draw_count` int(11) DEFAULT NULL,
  `draw_rewards` varchar(1000) DEFAULT NULL,
  `jack_pot_tag` tinyint(4) DEFAULT NULL,
  `luck_point` int(11) DEFAULT NULL,
  `draw_timestamp` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `user_unrivaled_monthly_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `accumulate_score` int(11) DEFAULT NULL,
  `rank_score` int(11) DEFAULT NULL,
  `last_score` int(11) DEFAULT 0,
  `battle_count` int(11) DEFAULT NULL,
  `buy_count` int(11) DEFAULT NULL,
  `last_refresh_time` bigint(20) DEFAULT NULL,
  `accumulate_reward_level` varchar(1000) DEFAULT NULL,
  `pay_count` varchar(1000) DEFAULT NULL,
  `buy_item_gold_count` varchar(1000) DEFAULT NULL,
  `in_level` tinyint(4) DEFAULT 0,
  `level_id` int(11) DEFAULT NULL,
  `init_item` varchar(1000) DEFAULT NULL,
  `my_key` varchar(1000) DEFAULT NULL,
  `finish` tinyint(4) DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_monthly_activity_crew` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `hero1_gid` int(11) DEFAULT NULL,
  `hero2_gid` int(11) DEFAULT NULL,
  `hero3_gid` int(11) DEFAULT NULL,
  `hero4_gid` int(11) DEFAULT NULL,
  `hero2_unlock` tinyint(4) DEFAULT NULL,
  `enhance_level` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_unrivaled_monthly_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `type` int(10) DEFAULT NULL,
  `enter_time` bigint(20) NOT NULL DEFAULT 0,
  `params1` bigint(20) NOT NULL DEFAULT 0,
  `params2` bigint(20) NOT NULL DEFAULT 0,
  `params3` bigint(20) NOT NULL DEFAULT 0,
  `params4` bigint(20) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `activity_type` (`activity_id`,`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `unrivaled_monthly_mail` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `item_gid` varchar(1000) NOT NULL COMMENT '道具信息',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `unrivaled_monthly_activity_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(10) DEFAULT NULL,
  `level` int(10) DEFAULT NULL,
  `count` int(10) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_pack_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `buy_count` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `hero_skin_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `hero_skin_gid` int(11) DEFAULT NULL,
  `hero_gid` int(11) DEFAULT NULL,
  `rank` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `survival_war_user` (
  `id` bigint(20) NOT NULL,
  `recycle_item` tinyint(4) DEFAULT '0' COMMENT '回收先锋赛季部分道具',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

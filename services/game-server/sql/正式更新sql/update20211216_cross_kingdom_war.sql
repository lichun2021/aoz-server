CREATE TABLE `valley_act` (
   `act_id` bigint(20) NOT NULL,
   `preview_time` bigint(20) NOT NULL,
   `start_time` bigint(20) NOT NULL,
   `end_time` bigint(20) NOT NULL,
   `endview_time` bigint(20) NOT NULL,
   `group_day_1` bigint(20) NOT NULL COMMENT '小组赛第一天，可准备第二天战斗布局，无战斗',
   `group_day_2` bigint(20) NOT NULL COMMENT '小组赛第二天，使用第一天的布局信息，可准备第三天的布局，有战斗',
   `group_day_3` bigint(20) NOT NULL COMMENT '小组赛第三天，使用第二天的布局信息，可准备第四天的布局，有战斗',
   `group_day_4` bigint(20) NOT NULL COMMENT '小组赛第四天，使用第三天的布局信息，可准备第五天的布局，有战斗',
   `group_day_5` bigint(20) NOT NULL COMMENT '小组赛第五天，有战斗，无准备阶段',
   `final_day_1` bigint(20) NOT NULL COMMENT '1/16决赛准备阶段，无战斗',
   `final_day_2` bigint(20) NOT NULL COMMENT '1/16决赛战斗阶段',
   `final_day_3` bigint(20) NOT NULL COMMENT '1/8决赛准备阶段',
   `final_day_4` bigint(20) NOT NULL COMMENT '1/8决赛战斗阶段',
   `final_day_5` bigint(20) NOT NULL COMMENT '1/4决赛准备阶段\n',
   `final_day_6` bigint(20) NOT NULL COMMENT '1/4决赛战斗阶段',
   `final_day_7` bigint(20) NOT NULL COMMENT '半决赛准备阶段',
   `final_day_8` bigint(20) NOT NULL COMMENT '半决赛战斗阶段',
   `final_day_9` bigint(20) NOT NULL COMMENT '决赛准备阶段',
   `final_day_10` bigint(20) NOT NULL COMMENT '决赛战斗阶段',
   `group_stage_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组赛匹配完成',
   `top32_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '32强匹配完成',
   `top16_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '16强准备完成',
   `top8_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '8强准备完成',
   `top4_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '4强准备完成',
   `top2_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '决赛准备完成',
   `champion_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '决赛完成',
   `group_1_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组赛第1轮防守阵型设置完成',
   `group_2_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组赛第2轮防守阵型设置完成',
   `group_3_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组赛第3轮防守阵型设置完成',
   `group_4_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组赛第4轮防守阵型设置完成',
   `top_32_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '淘汰赛1/16防守阵型设置完成',
   `top_16_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '淘汰赛1/8防守阵型设置完成',
   `top_8_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '淘汰赛1/4防守阵型设置完成',
   `top_4_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '淘汰赛半决赛防守阵型设置完成',
   `top_2_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '淘汰赛决赛防守阵型设置完成',
   PRIMARY KEY (`act_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_grade` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `alli_id` bigint(20) NOT NULL,
   `act_id` bigint(20) NOT NULL,
   `grade` int(11) NOT NULL COMMENT '进阶等级 1:小组赛  2:32强 3:16强 4:8强 5:4强 6:决赛 7:冠军',
   `group_id` int(11) DEFAULT NULL COMMENT '小组赛分组id 1-16',
   `final_group_id` int(11) DEFAULT NULL COMMENT '淘汰赛分组id 1-16',
   `alli_group` int(11) DEFAULT NULL COMMENT '服务器分组 配置',
   `server_id` int(10) NOT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_alli` (`act_id`,`alli_id`),
   KEY `server_id` (`server_id`),
   KEY `act_server` (`act_id`,`server_id`) USING BTREE
 ) ENGINE=InnoDB AUTO_INCREMENT=6909 DEFAULT CHARSET=utf8;

CREATE TABLE `valley_alli_info` (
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

 CREATE TABLE `valley_user_info` (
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
   `icon_box` int(10) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `alliance_id` (`alliance_id`) USING BTREE,
   KEY `server_id` (`server_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `valley_war` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `start_time` bigint(20) DEFAULT NULL,
   `end_time` bigint(20) DEFAULT NULL,
   `act_id` bigint(20) DEFAULT NULL,
   `battle_server_id` int(11) DEFAULT NULL,
   `att_alli_id` bigint(20) DEFAULT NULL,
   `def_alli_id` bigint(20) DEFAULT NULL,
   `group_id` int(11) DEFAULT NULL,
   `atk_score` int(11) DEFAULT NULL,
   `def_score` int(11) DEFAULT NULL,
   `atk_member_count` int(11) DEFAULT NULL,
   `atk_lost_count` int(11) DEFAULT NULL,
   `alli_group` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `act_id` (`act_id`) USING BTREE,
   KEY `group_id` (`group_id`),
   KEY `alli_group` (`alli_group`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `valley_server_config` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `extranet_ip` varchar(1000) DEFAULT NULL,
   `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
   `extranet_http_port` int(11) NOT NULL DEFAULT '0',
   `intranet_ip` varchar(1000) DEFAULT NULL,
   `intranet_port` int(11) NOT NULL DEFAULT '0',
   `status` int(11) NOT NULL DEFAULT '0',
   PRIMARY KEY (`id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `valley_act_server` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `server_id` int(11) DEFAULT NULL,
   `init_time` bigint(20) DEFAULT NULL,
   `pre_mt` bigint(20) DEFAULT NULL COMMENT 'previewMailTime',
   `pre_st_mt` bigint(20) DEFAULT NULL COMMENT 'previewStartMailTime',
   `gr_mt` bigint(20) DEFAULT NULL COMMENT 'groupResultMailTime',
   `stf_mt` bigint(20) DEFAULT NULL COMMENT 'sixteenthFinalMailTime',
   `ef_mt` bigint(20) DEFAULT NULL COMMENT 'eighthFinalMailTime',
   `qf_mt` bigint(20) DEFAULT NULL COMMENT 'quarterFinalMailTime',
   `sf_mt` bigint(20) DEFAULT NULL COMMENT 'semiFinalMailTime',
   `f_mt` bigint(20) DEFAULT NULL COMMENT 'finalMailTime',
   `stl_mt` bigint(20) DEFAULT NULL COMMENT 'settleMailTime',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_server` (`act_id`,`server_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_inspire` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) NOT NULL,
   `alli_id` bigint(20) NOT NULL,
   `in_progress` varchar(45) DEFAULT NULL,
   `active` varchar(45) DEFAULT NULL,
   `last_inspire_time` int(11) DEFAULT NULL,
   `inspire_count` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_alli` (`act_id`,`alli_id`)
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
 
 
 CREATE TABLE `valley_battle_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT NULL,
  `node_id` int(10) DEFAULT NULL,
  `att_alli_short_name` varchar(200) DEFAULT NULL,
  `att_user_name` varchar(200) DEFAULT NULL,
  `att_server_id` int(4) DEFAULT NULL,
  `def_alli_short_name` varchar(200) DEFAULT NULL,
  `def_user_name` varchar(200) DEFAULT NULL,
  `def_server_id` int(4) DEFAULT NULL,
  `kill_count` int(10) DEFAULT '0',
  `battle_time` int(11) DEFAULT '0',
  `is_attack_win` tinyint(10) DEFAULT NULL,
  `att_user_id` bigint(20) DEFAULT '0',
  `def_user_id` bigint(20) DEFAULT '0',
  `lost_count` int(10) DEFAULT '0',
  `item_buff` int(11) DEFAULT '0',
  `item_id` int(11) DEFAULT '0',
  `item_level` int(11) DEFAULT '0',
  `attacker_lost_power` int(11) DEFAULT '0',
  `defender_lost_power` int(11) DEFAULT '0',
  `attacker_old_power` int(11) DEFAULT '0',
  `attacker_system_icon` bigint(20) DEFAULT '0',
  `attacker_custom_icon` bigint(20) DEFAULT '0',
  `defender_system_icon` bigint(20) DEFAULT '0',
  `defender_custom_icon` bigint(20) DEFAULT '0',
  `attk_iconbox` int(11) DEFAULT '0',
  `def_iconbox` int(11) DEFAULT '0',
  `attacker_die` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_battle_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` int(11) DEFAULT NULL,
  `end_time` int(11) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `data` mediumtext,
  `date_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `date_id` (`date_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_formation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `act_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `set_time` bigint(20) DEFAULT NULL,
  `server_id` int(20) DEFAULT NULL,
  `join_time` bigint(20) DEFAULT NULL,
  `battled` bigint(20) DEFAULT NULL,
  `soldiers` varchar(2000) DEFAULT NULL,
  `techs` varchar(2000) DEFAULT NULL,
  `buff_list` varchar(2000) DEFAULT '',
  `item_buffs` varchar(1000) DEFAULT '',
  `item_buff` int(11) DEFAULT '0',
  `item_id` int(11) DEFAULT '0',
  `item_level` int(11) DEFAULT '0',
  `use_user` bigint(20) DEFAULT '0',
  `titan_battle_info` VARCHAR(1000) NULL COMMENT '泰坦战斗信息',
  `titan_skin_info` VARCHAR(1000) NULL COMMENT '泰坦皮肤',
  PRIMARY KEY (`id`),
  UNIQUE KEY `act_user` (`act_id`,`user_id`,`node_id`),
  UNIQUE KEY `act_alli_user` (`act_id`,`alliance_id`,`user_id`),
  KEY `user_id` (`user_id`),
  KEY `act_id` (`act_id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `node_id` (`node_id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_server_info` (
  `id` int(10) NOT NULL DEFAULT '0',
  `kingdom_alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `kingdom_name` varchar(2000) DEFAULT '',
  `kingdom_flag` int(10) DEFAULT '0',
  `king_id` bigint(20) DEFAULT '0',
  `king_name` varchar(2000) DEFAULT '',
  `king_alli_power` bigint(20) DEFAULT '0',
  `open` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_formation_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `alli_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `node_id` int(4) DEFAULT NULL,
  `new_node_id` int(4) DEFAULT NULL,
  `f_type` int(4) DEFAULT NULL,
  `set_time` int(11) DEFAULT NULL,
  `item_buff` int(11) DEFAULT '0',
  `item_id` int(11) DEFAULT '0',
  `item_level` int(11) DEFAULT '0',
  `formation_user_id` bigint(20) DEFAULT NULL,
  `node_score1` int(11) DEFAULT '0',
  `node_score2` int(11) DEFAULT '0',
  `user_id1` bigint(20) DEFAULT NULL,
  `user_id2` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `act_id` (`act_id`) USING BTREE,
  KEY `alli_id` (`alli_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;


CREATE TABLE `valley_war_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT NULL,
  `node_id` int(10) DEFAULT NULL,
  `win_user_id` bigint(20) DEFAULT NULL,
  `win_alli_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `alli_id` bigint(20) DEFAULT NULL,
  `old_sol` varchar(2000) DEFAULT NULL,
  `new_sol` varchar(2000) DEFAULT NULL,
  `techs` varchar(2000) DEFAULT NULL,
  `spy_id` varchar(2000) DEFAULT NULL,
  `kill_sol` varchar(2000) DEFAULT NULL,
  `def_count` int(4) DEFAULT '0',
  `buff_list` varchar(1000) DEFAULT '',
  `item_buffs` varchar(500) DEFAULT '',
  `item_buff` int(11) DEFAULT '0',
  `item_id` int(11) DEFAULT '0',
  `item_level` int(11) DEFAULT '0',
  `titan_battle_info` VARCHAR(1000) NULL COMMENT '泰坦战斗信息',
  `titan_skin_info` VARCHAR(1000) NULL COMMENT '泰坦皮肤',
  `score` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`),
  KEY `node_id` (`node_id`),
  KEY `win_user_id` (`win_user_id`),
  KEY `win_alli_id` (`win_alli_id`),
  KEY `user_id` (`user_id`),
  KEY `alli_id` (`alli_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_retreat_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `act_id` bigint(20) NOT NULL DEFAULT '0',
  `enter_time` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(11) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',
  `retreat` tinyint(11) DEFAULT '0',
  `ftype` int(11) NOT NULL DEFAULT '0',
  `node_id` int(11) NOT NULL DEFAULT '0',
  `operate_user_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `act_id` (`act_id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_spy_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT NULL,
  `node_id` int(10) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `soliders` varchar(2000) DEFAULT NULL,
  `techs` varchar(2000) DEFAULT NULL,
  `spy_time` int(10) DEFAULT '0',
  `alli_short_name` varchar(100) DEFAULT '0',
  `user_name` varchar(100) DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `item_buff` int(11) DEFAULT '0',
  `item_id` int(11) DEFAULT '0',
  `item_level` int(11) DEFAULT '0',
  `buff_list` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`),
  KEY `node_id` (`node_id`),
  KEY `user_id` (`user_id`),
  KEY `alli_id` (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_user` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `activity_id` bigint(20) NOT NULL DEFAULT '0',
   `war_id` bigint(20) NOT NULL DEFAULT '0',
   `user_id` bigint(20) NOT NULL DEFAULT '0',
   `alliance_id` bigint(20) NOT NULL DEFAULT '0',
   `server_id` int(10) NOT NULL DEFAULT '0',
   `score` bigint(20) NOT NULL DEFAULT '0',
   `kill_sol` varchar(2000) DEFAULT '',
   `old_sol` varchar(2000) DEFAULT '',
   `new_sol` varchar(2000) DEFAULT '',
   `techs` varchar(2000) DEFAULT '',
   `spy_count` int(4) DEFAULT '0',
   `att_node_id` int(4) DEFAULT '0',
   `item_buffs` varchar(1000) DEFAULT '',
   `item_buff` int(11) DEFAULT '0',
   `item_id` int(11) DEFAULT '0',
   `item_level` int(11) DEFAULT '0',
   `titan_battle_info` varchar(1000) DEFAULT NULL COMMENT '泰坦战斗信息',
   `titan_skin_info` varchar(1000) DEFAULT NULL COMMENT '泰坦皮肤',
   `buff_list` varchar(1000) DEFAULT '',
   PRIMARY KEY (`id`),
   KEY `activity_id` (`activity_id`) USING BTREE,
   KEY `war_id` (`war_id`) USING BTREE,
   KEY `alliance_id` (`alliance_id`) USING BTREE,
   KEY `server_id` (`server_id`) USING BTREE,
   KEY `user_id` (`user_id`),
   KEY `act_user` (`activity_id`,`user_id`)
 ) ENGINE=InnoDB AUTO_INCREMENT=82 DEFAULT CHARSET=utf8;

CREATE TABLE `valley_item_take_effect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `act_id` bigint(20) NOT NULL DEFAULT '0',
  `effect_time` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0' COMMENT '所在阶段',
  `gid` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `complete` int(11) DEFAULT '0' COMMENT '是否执行完成',
  `warid` bigint(20) NOT NULL DEFAULT '0',
  `attk_server_id` int(11) DEFAULT '0',
  `attk_alli_name` varchar(1000) DEFAULT NULL,
  `attk_alli_short_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `act_id` (`act_id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

 ALTER TABLE `mail_pvp` ADD COLUMN `valley_war_id` bigint(20) DEFAULT '0';
 ALTER TABLE `mail_pvp` ADD COLUMN `valley_war_name` varchar(50) DEFAULT NULL;
 
 CREATE TABLE `valley_alliance_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `act_alli_node` (`act_id`,`alliance_id`,`node_id`),
  KEY `act_id` (`act_id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `node_id` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_user_act_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL,
   `act_id` bigint(20) NOT NULL,
   `alli_group` int(11) DEFAULT NULL,
   `score` int(11) NOT NULL DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act` (`act_id`,`alli_group`)
 ) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8;

CREATE TABLE `big_hit_broadcast_s` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
  `server_id` int(11) DEFAULT '0' COMMENT '服id',
  `value` varchar(40) DEFAULT '' COMMENT '玩家名字',
  `add_time_int` int(11) DEFAULT NULL COMMENT '生成时间',
  `group_id` int(11) DEFAULT NULL COMMENT '分组的Id',
  `user_id` bigint(20) DEFAULT '0',
  `mojo_val` int(11) DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `act_id_idx` (`activity_id`,`group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='黄金暴击跨服广播';

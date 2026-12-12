CREATE TABLE `three_kingdom_act` (
  `act_id` bigint(20) NOT NULL,
  `preview_time` bigint(20) NOT NULL,
  `start_time` bigint(20) NOT NULL,
  `end_time` bigint(20) NOT NULL,
  `endview_time` bigint(20) NOT NULL,
  `gen_grade_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '服务器分组匹配完成',
  `group_day_1` bigint(20) NOT NULL COMMENT '小组赛第一天，可准备第二天战斗布局，无战斗',
  `group_day_2` bigint(20) NOT NULL COMMENT '小组赛第二天，使用第一天的布局信息，可准备第三天的布局，有战斗',
  `group_day_3` bigint(20) NOT NULL COMMENT '小组赛第三天，使用第二天的布局信息，可准备第四天的布局，有战斗',
  `group_day_4` bigint(20) NOT NULL COMMENT '小组赛第四天，使用第三天的布局信息，可准备第五天的布局，有战斗',
  `group_day_5` bigint(20) NOT NULL COMMENT '小组赛第五天，使用第四天的布局信息，可准备第五天的布局，有战斗',
  `final_day_1` bigint(20) NOT NULL COMMENT '积分赛准备第二天',
  `final_day_2` bigint(20) NOT NULL COMMENT '积分赛第二天，使用第一天的布局信息，有战斗',
  `final_day_3` bigint(20) NOT NULL COMMENT '积分赛准备第四天',
  `final_day_4` bigint(20) NOT NULL COMMENT '积分赛第四天，使用第3天的布局信息有战斗',
  `final_day_5` bigint(20) NOT NULL COMMENT '积分赛准备第6天',
  `final_day_6` bigint(20) NOT NULL COMMENT '积分赛第6天，使用第5天的布局信息',
  `group_stage_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组赛匹配完成',
  `group1_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组第二天完成',
  `group2_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组第三天完成',
  `group3_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组第四天完成',
  `group4_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '小组第五天完成',
  `final1_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '第一轮匹配完成',
  `final1_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '防守阵型第一场设置完成',
  `final2_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '第二轮准备完成',
  `final2_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '防守阵型第二场设置完成',
  `final3_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '第三轮准备完成',
  `final3_def_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '防守阵型第三场设置完成',
  `result_prepared` tinyint(1) NOT NULL DEFAULT '0' COMMENT '积分赛完成发奖状态',
  `send_other_rwd_prepared` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `three_kingdom_alli_info` (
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
  PRIMARY KEY (`id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_act_server` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `init_time` bigint(20) DEFAULT NULL,
  `pre_mt` bigint(20) DEFAULT NULL COMMENT 'previewMailTime',
  `pre_st_mt` bigint(20) DEFAULT NULL COMMENT 'previewStartMailTime',
  `gr_mt` bigint(20) DEFAULT NULL COMMENT 'groupResultMailTime',
  `stl_mt` bigint(20) DEFAULT '0' COMMENT 'settleMailTime',
  `sor_mt` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `act_server` (`act_id`,`server_id`),
  KEY `sid_idx` (`server_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8;



CREATE TABLE `three_kingdom_server_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_grade` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alli_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `grade` int(11) NOT NULL COMMENT '进阶等级 1:小组赛  2:积分赛',
  `group_id` int(11) DEFAULT NULL COMMENT '小组赛分组id 1-16',
  `final_group_id` int(11) DEFAULT NULL COMMENT '积分赛分组id 1-16',
  `alli_group` int(11) DEFAULT NULL COMMENT '服务器分组 配置',
  `server_id` int(10) NOT NULL,
  `group_score` int(11) DEFAULT '0',
  `final_score` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `act_alli` (`act_id`,`alli_id`,`server_id`),
  KEY `server_id` (`server_id`),
  KEY `actId_alli_grade` (`act_id`,`alli_group`,`grade`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `three_kingdom_user_info` (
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
  `titan_battle_info` varchar(1000) DEFAULT NULL COMMENT '泰坦战斗信息',
  `titan_skin_info` varchar(1000) DEFAULT NULL COMMENT '泰坦皮肤',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  `act_id` bigint(20) DEFAULT NULL,
  `battle_server_id` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `alli_group` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `wai_id_alli_id` (`id`,`alli_group`),
  KEY `act_id_alliId_start_t` (`act_id`,`alli_group`,`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_war_realm` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `war_id` bigint(20) NOT NULL,
   `att_alli_id` bigint(20) NOT NULL,
   `atk_score` int(11) DEFAULT '0',
   `atk_member_count` int(11) DEFAULT '0',
   `atk_lost_count` int(11) DEFAULT '0',
   `idx` int(11) NOT NULL,
   `act_id` bigint(20) NOT NULL DEFAULT '0',
   `atk_member_list` varchar(2000) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `war_id` (`war_id`),
   KEY `act_alli` (`act_id`,`att_alli_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `three_kingdom_prepare_node` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT NULL,
   `node_id` bigint(20) DEFAULT NULL,
   `item_user_id` bigint(20) DEFAULT '0',
   `item_id` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_alli_node` (`act_id`,`alliance_id`,`node_id`),
   KEY `act_id` (`act_id`),
   KEY `alliance_id` (`alliance_id`),
   KEY `node_id` (`node_id`)
 ) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_defend_formation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `act_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `soldiers` varchar(2000) DEFAULT NULL,
  `techs` varchar(2000) DEFAULT NULL,
  `buff_list` varchar(2000) DEFAULT '',
  `titan_battle_info` varchar(1000) DEFAULT NULL COMMENT '泰坦战斗信息',
  `titan_skin_info` varchar(1000) DEFAULT NULL COMMENT '泰坦皮肤',
  `inherit_count` int(11) DEFAULT '0',
  `titan_power_list` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `act_user` (`act_id`,`user_id`,`node_id`,`alliance_id`),
  KEY `alliance_id` (`alliance_id`),
  KEY `act_alli_user` (`act_id`,`alliance_id`,`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1922 DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_user_act_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `alli_group` int(11) DEFAULT NULL,
  `score` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`,`alli_group`,`score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_formation_log` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `alli_id` bigint(20) DEFAULT NULL,
   `user_id` bigint(20) DEFAULT NULL,
   `node_id` int(4) DEFAULT NULL,
   `new_node_id` int(4) DEFAULT NULL,
   `f_type` int(4) DEFAULT NULL,
   `set_time` int(11) DEFAULT NULL,
   `item_id` int(11) DEFAULT '0',
   `item_level` int(11) DEFAULT '0',
   `formation_user_id` bigint(20) DEFAULT NULL,
   `island_id1` int(11) DEFAULT '0',
   `island_id2` int(11) DEFAULT '0',
   `user_id1` bigint(20) DEFAULT NULL,
   `user_id2` bigint(20) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `act_id` (`act_id`) USING BTREE,
   KEY `alli_id` (`alli_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_war_node` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `war_id` bigint(20) DEFAULT NULL,
   `war_realm_id` bigint(20) DEFAULT NULL,
   `node_id` int(10) DEFAULT NULL,
   `win_user_id` bigint(20) DEFAULT NULL,
   `win_alli_id` bigint(20) DEFAULT NULL,
   `def_user_id` bigint(20) DEFAULT NULL COMMENT '防守方userid',
   `def_alli_id` bigint(20) DEFAULT NULL COMMENT '防守方联盟id',
   `atk_alli_id` bigint(20) DEFAULT NULL COMMENT '进攻方联盟id',
   `old_sol` varchar(2000) DEFAULT NULL,
   `new_sol` varchar(2000) DEFAULT NULL,
   `techs` varchar(2000) DEFAULT NULL,
   `kill_sol` varchar(2000) DEFAULT NULL,
   `def_count` int(4) DEFAULT '0',
   `buff_list` varchar(1000) DEFAULT '',
   `item_id` int(11) DEFAULT '0',
   `item_level` int(11) DEFAULT '0',
   `titan_battle_info` varchar(1000) DEFAULT NULL COMMENT '泰坦战斗信息',
   `titan_skin_info` varchar(1000) DEFAULT NULL COMMENT '泰坦皮肤',
   `node_open` int(11) DEFAULT '0' COMMENT '节点是否翻开',
   `inherit_count` int(11) DEFAULT '0' COMMENT '传承之力道具buff累计次数',
   `titan_power_list` varchar(1000) DEFAULT NULL COMMENT '泰坦战力信息',
   PRIMARY KEY (`id`),
   KEY `war_node` (`war_realm_id`,`atk_alli_id`,`def_alli_id`,`node_id`),
   KEY `war_alli_atk` (`war_realm_id`,`atk_alli_id`),
   KEY `war_alli_def` (`war_id`,`def_user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_inspire` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) NOT NULL,
   `alli_id` bigint(20) NOT NULL,
   `buff_in_progress` varchar(45) DEFAULT NULL,
   `buff_active` varchar(45) DEFAULT NULL,
   `last_inspire_time` int(11) DEFAULT NULL,
   `inspire_count` int(11) DEFAULT NULL,
   `debuff_in_progress` varchar(100) DEFAULT NULL,
   `debuff_active` varchar(45) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_alli` (`act_id`,`alli_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_break_log` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `war_id` bigint(20) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT NULL,
   `inspire_type` tinyint(4) DEFAULT NULL COMMENT '1 破坏 2 受损',
   `timestamp` int(11) DEFAULT NULL,
   `alli_name` varchar(100) DEFAULT NULL,
   `user_name` varchar(100) DEFAULT NULL,
   `inspire_id` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `act` (`act_id`,`war_id`,`alliance_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 
 CREATE TABLE `three_kingdom_war_user` (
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
  `operate_node_id` bigint(20) DEFAULT '0',
  `item_buffs` varchar(1000) DEFAULT '',
  `item_buff` int(11) DEFAULT '0',
  `item_id` int(11) DEFAULT '0',
  `item_level` int(11) DEFAULT '0',
  `open_dice_count` int(11) DEFAULT '0' COMMENT '打开幸运骰子次数',
  `win_count` int(11) DEFAULT '0' COMMENT '连胜次数',
  `storm_item_count` int(11) DEFAULT '0' COMMENT '使用能量风暴道具次数',
  `revive_count` int(11) DEFAULT '0' COMMENT '复活道具使用次数',
  `titan_battle_info` varchar(1000) DEFAULT NULL COMMENT '泰坦战斗信息',
  `titan_skin_info` varchar(1000) DEFAULT NULL COMMENT '泰坦皮肤',
  `buff_list` varchar(1000) DEFAULT NULL,
  `dice_buff_gids` varchar(1000) DEFAULT NULL COMMENT '幸运骰子增加buff配置gids',
  `titan_power_list` varchar(1000) DEFAULT NULL COMMENT '泰坦战力信息',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `user_id` (`user_id`),
  KEY `act_user` (`activity_id`,`user_id`),
  KEY `activity_id` (`activity_id`),
  KEY `score` (`score`),
  KEY `warid_alliid` (`war_id`,`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `three_kingdom_battle_log` (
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
  `win_count` int(11) DEFAULT '0',
  `mail_data` longtext,
  `attack_alliance_id` bigint(20) DEFAULT '0',
  `defend_alliance_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `three_kingdom_item_take_effect` (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_retreat_item` (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_spy_info` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `war_id` bigint(20) DEFAULT NULL,
   `war_realm_id` bigint(20) DEFAULT NULL,
   `def_alli_id` bigint(20) DEFAULT NULL,
   `node_id` int(10) DEFAULT NULL,
   `soliders` varchar(2000) DEFAULT NULL,
   `techs` varchar(2000) DEFAULT NULL,
   `spy_time` int(10) DEFAULT '0',
   `item_id` int(11) DEFAULT '0',
   `item_level` int(11) DEFAULT '0',
   `buff_list` varchar(1000) DEFAULT '',
   PRIMARY KEY (`id`),
   KEY `node_id` (`node_id`) USING BTREE,
   KEY `war_realm_id` (`war_id`),
   KEY `war_node` (`war_realm_id`,`def_alli_id`,`node_id`) USING BTREE,
   KEY `alli` (`def_alli_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
 
 CREATE TABLE `three_kingdom_lucky_dice` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `war_id` bigint(20) DEFAULT NULL,
   `war_realm_id` bigint(20) DEFAULT NULL,
   `node_id` int(11) DEFAULT NULL,
   `def_alli_id` bigint(20) DEFAULT NULL COMMENT '防守方联盟id',
   `atk_alli_id` bigint(20) DEFAULT NULL COMMENT '进攻方联盟id',
   `dice_gid` int(11) DEFAULT NULL,
   `drop_userid` bigint(20) DEFAULT NULL COMMENT '哪个玩家触发掉落的',
   `drop_time` bigint(20) DEFAULT NULL COMMENT '掉落时间',
   `open_userid` bigint(20) DEFAULT NULL COMMENT '打开箱子的玩家',
   `select_buff_gid` int(11) DEFAULT NULL COMMENT '选择的buffgid',
   `refresh_count` int(11) DEFAULT NULL COMMENT '刷新次数',
   `buff_gid` varchar(1000) DEFAULT NULL COMMENT '箱子开出的buff 对应配置gid',
   PRIMARY KEY (`id`),
   KEY `war_node` (`war_realm_id`,`atk_alli_id`,`def_alli_id`,`node_id`),
   KEY `war_alli_atk` (`war_realm_id`,`atk_alli_id`),
   KEY `war_alli_def` (`war_realm_id`,`def_alli_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
 
 CREATE TABLE `three_kingdom_battle_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` int(11) DEFAULT NULL,
  `end_time` int(11) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `data` mediumtext,
  `date_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `date_id` (`date_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_base_destroy_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT NULL,
  `att_alli_name` varchar(200) DEFAULT NULL,
  `att_server_id` int(4) DEFAULT NULL,
  `def_alli_name` varchar(200) DEFAULT NULL,
  `def_server_id` int(4) DEFAULT NULL,
  `battle_time` int(11) DEFAULT '0',
  `score` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `mail_pvp` 
ADD COLUMN `tk_war_id` BIGINT(20) NULL DEFAULT '0',
ADD COLUMN `tk_war_name` VARCHAR(50) NULL DEFAULT NULL ;

CREATE TABLE `three_kingdom_final_his_rank` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(1000) DEFAULT NULL,
  `short_name` varchar(1000) DEFAULT NULL,
  `flag` varchar(45) NOT NULL,
  `power` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL,
  `member_count` int(10) DEFAULT '0',
  `common_score` bigint(20) NOT NULL DEFAULT '0',
  `common_index` int(10) NOT NULL,
  `server_group_id` int(10) NOT NULL,
  `act_id` bigint(20) NOT NULL DEFAULT '0',
  `period` int(10) DEFAULT '0',
  `alli_id` bigint(20) DEFAULT '0',
  `final_group_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_act_g_p` (`act_id`,`server_group_id`,`period`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



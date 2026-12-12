ALTER TABLE `legend_war_node_city` 
ADD COLUMN `title_effect` int(10) DEFAULT '0';

ALTER TABLE `expedition_war_node_city` 
ADD COLUMN `title_effect` int(10) DEFAULT '0';

CREATE TABLE `super_carnival_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `week_start_time` bigint(20) NOT NULL DEFAULT '0',
  `start_time` bigint(20) NOT NULL DEFAULT '0',
  `finish_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `week_start_time` (`week_start_time`) USING BTREE,
  KEY `start_time` (`start_time`) USING BTREE,
  KEY `finish_time` (`finish_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服激战开始结束时间';

CREATE TABLE `super_carnival_war_alli` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  `alli_name` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `alliance_id_normal` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服激战联盟积分';

CREATE TABLE `super_carnival_war_realm` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(11) NOT NULL DEFAULT '0',
  `score` bigint(20) NOT NULL DEFAULT '0',
  `reward` tinyint(4) DEFAULT '0',
  `super_sarnival_war_ticket` tinyint(4) DEFAULT '0' COMMENT '是否发送了激战的门票',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服激战服务器匹配关系表';

CREATE TABLE `super_carnival_war_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `score` bigint(20) DEFAULT '0',
  `last_login_time` int(10) DEFAULT '0',
  `rwd_box1` tinyint(4) DEFAULT '0',
  `rwd_box2` tinyint(4) DEFAULT '0',
  `rwd_box3` tinyint(4) DEFAULT '0',
  `rwd_box4` tinyint(4) DEFAULT '0',
  `rwd_box5` tinyint(4) DEFAULT '0',
  `user_name` varchar(1000) DEFAULT '',
  `city_lvl` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `server_id_normal` (`server_id`) USING BTREE,
  KEY `alliance_id_normal` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服激战玩家信息';

CREATE TABLE `super_cycle_match` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `week_start_time` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `group_id` varchar(100) DEFAULT '',
  `top3_alli_power_aveg` double DEFAULT '0',
  `top10_user_power_aveg` double DEFAULT '0',
  `top1_alli_power` double DEFAULT '0',
  `lvl26_29` int(10) DEFAULT '0',
  `lvl30_33` int(10) DEFAULT '0',
  `lvl34_35` int(10) DEFAULT '0',
  `winner_rate` double DEFAULT '0',
  `winner_count` int(10) DEFAULT '0',
  `lose_count` int(10) DEFAULT '0',
  `last_fight1` int(10) DEFAULT '0',
  `last_fight2` int(10) DEFAULT '0',
  `match_score` double DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `week_start_time_normal` (`week_start_time`) USING BTREE,
  KEY `server_id_normal` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '辅助跨服大循环匹配信息的表格';

CREATE TABLE `super_cycle_time` (
  `server_id` int(11) NOT NULL,
  `next_time` bigint(20) NOT NULL DEFAULT '0',
  `adjust_reward_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '每个服的跨服大循环时间匹配？';

CREATE TABLE `super_cycle_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `week_start_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '本周开始时间,一般为星期一0点',
  `power_st` bigint(20) NOT NULL DEFAULT '0' COMMENT '提升战力阶段开始时间',
  `power_et` bigint(20) NOT NULL DEFAULT '0' COMMENT '提升战力阶段结束时间',
  `recruit_st` bigint(20) NOT NULL DEFAULT '0' COMMENT '招兵阶段开始时间',
  `recruit_et` bigint(20) NOT NULL DEFAULT '0' COMMENT '招兵阶段结束时间',
  `farm_st` bigint(20) NOT NULL DEFAULT '0' COMMENT '采集阶段开始时间',
  `farm_et` bigint(20) NOT NULL DEFAULT '0' COMMENT '采集阶段结束时间',
  `npc_st` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀npc怪阶段开始时间',
  `npc_et` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀npc怪阶段结束时间',
  `kill_st` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀敌阶段开始时间',
  `kill_et` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀敌阶段结束时间',
  `carnival1_st` bigint(20) DEFAULT '0' COMMENT '激战阶段开始时间',
  `carnival1_et` bigint(20) DEFAULT '0' COMMENT '激战阶段结束时间',
  `carnival2_st` bigint(20) DEFAULT '0' COMMENT '预留,暂时没有含义',
  `carnival2_et` bigint(20) DEFAULT '0' COMMENT '预留,暂时没有含义',
  `carnival3_st` bigint(20) DEFAULT '0' COMMENT '预留,暂时没有含义',
  `carnival3_et` bigint(20) DEFAULT '0' COMMENT '预留,暂时没有含义',
  PRIMARY KEY (`id`),
  KEY `week_start_time` (`week_start_time`) USING BTREE,
  KEY `power_st` (`power_st`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服大循环时间控制';

CREATE TABLE `super_cycle_war_alli` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联super_cycle_war的id',
  `server_id` int(11) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `power_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '提升战力阶段积分',
  `recruit_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '招兵阶段积分',
  `farm_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '采集阶段积分',
  `npc_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀npc怪阶段积分',
  `kill_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀敌阶段积分',
  `total_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '总积分',
  `alli_name` varchar(1000) DEFAULT '' COMMENT '联盟名字',
  `carnival1_score` bigint(20) DEFAULT '0' COMMENT '激战阶段积分',
  `carnival2_score` bigint(20) DEFAULT '0' COMMENT '预留,暂时没有含义',
  `carnival3_score` bigint(20) DEFAULT '0' COMMENT '预留,暂时没有含义',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服大循环联盟积分';

CREATE TABLE `super_cycle_war_realm` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联super_cycle_war的id',
  `server_id` int(11) NOT NULL DEFAULT '0',
  `power_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '提升战力阶段积分',
  `power_reward` tinyint(4) NOT NULL DEFAULT '0' COMMENT '提升战力阶段奖励发放标志',
  `recruit_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '招兵阶段积分',
  `recruit_reward` tinyint(4) NOT NULL DEFAULT '0' COMMENT '招兵阶段奖励发放标志',
  `farm_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '采集阶段积分',
  `farm_reward` tinyint(4) NOT NULL DEFAULT '0' COMMENT '采集阶段奖励发放标志',
  `npc_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀npc怪阶段积分',
  `npc_reward` tinyint(4) NOT NULL DEFAULT '0' COMMENT '杀npc怪阶段奖励发放标志',
  `kill_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀敌阶段积分',
  `kill_reward` tinyint(4) NOT NULL DEFAULT '0' COMMENT '杀敌阶段奖励发放标志',
  `total_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '总积分',
  `total_reward` tinyint(4) NOT NULL DEFAULT '0' COMMENT '总积分奖励发放标志',
  `space_war_ticket` tinyint(4) DEFAULT '0' COMMENT '时空门票是否发送标志',
  `carnival1_score` bigint(20) DEFAULT '0' COMMENT '激战阶段积分',
  `carnival1_reward` tinyint(4) DEFAULT '0' COMMENT '激战阶段奖励发放标志',
  `carnival2_score` bigint(20) DEFAULT '0',
  `carnival2_reward` tinyint(4) DEFAULT '0',
  `carnival3_score` bigint(20) DEFAULT '0',
  `carnival3_reward` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服大循环服务器积分';

CREATE TABLE `super_cycle_war_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联super_cycle_war的id',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(11) NOT NULL DEFAULT '0',
  `power_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '提升战力阶段积分',
  `power_ext` longtext,
  `power_box1` tinyint(4) NOT NULL DEFAULT '0' COMMENT '提升战力第1阶段奖励发放标志',
  `power_box2` tinyint(4) NOT NULL DEFAULT '0' COMMENT '提升战力第2阶段奖励发放标志',
  `power_box3` tinyint(4) NOT NULL DEFAULT '0' COMMENT '提升战力第3阶段奖励发放标志',
  `recruit_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '招募阶段积分',
  `recruit_ext` longtext,
  `recruit_box1` tinyint(4) NOT NULL DEFAULT '0' COMMENT '招募第1阶段奖励发放标志',
  `recruit_box2` tinyint(4) NOT NULL DEFAULT '0' COMMENT '招募第2阶段奖励发放标志',
  `recruit_box3` tinyint(4) NOT NULL DEFAULT '0' COMMENT '招募第3阶段奖励发放标志',
  `farm_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '采集阶段积分',
  `farm_ext` longtext,
  `farm_box1` tinyint(4) NOT NULL DEFAULT '0' COMMENT '采集第1阶段奖励发放标志',
  `farm_box2` tinyint(4) NOT NULL DEFAULT '0' COMMENT '采集第2阶段奖励发放标志',
  `farm_box3` tinyint(4) NOT NULL DEFAULT '0' COMMENT '采集第3阶段奖励发放标志',
  `npc_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀npc怪阶段积分',
  `npc_ext` longtext,
  `npc_box1` tinyint(4) NOT NULL DEFAULT '0' COMMENT '杀npc怪第1阶段奖励发放标志',
  `npc_box2` tinyint(4) NOT NULL DEFAULT '0' COMMENT '杀npc怪第2阶段奖励发放标志',
  `npc_box3` tinyint(4) NOT NULL DEFAULT '0' COMMENT '杀npc怪第3阶段奖励发放标志',
  `kill_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '杀敌阶段积分',
  `kill_ext` longtext,
  `kill_box1` tinyint(4) NOT NULL DEFAULT '0' COMMENT '杀敌第1阶段奖励发放标志',
  `kill_box2` tinyint(4) NOT NULL DEFAULT '0' COMMENT '杀敌第2阶段奖励发放标志',
  `kill_box3` tinyint(4) NOT NULL DEFAULT '0' COMMENT '杀敌第3阶段奖励发放标志',
  `total_score` bigint(20) NOT NULL DEFAULT '0' COMMENT '总积分',
  `user_name` varchar(1000) DEFAULT '',
  `power_box4` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `power_box5` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `recruit_box4` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `recruit_box5` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `farm_box4` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `farm_box5` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `npc_box4` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `npc_box5` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `kill_box4` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `kill_box5` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival1_score` bigint(20) DEFAULT '0' COMMENT '激战阶段积分',
  `carnival1_box1` tinyint(4) DEFAULT '0' COMMENT '激战第1阶段奖励发放标志',
  `carnival1_box2` tinyint(4) DEFAULT '0' COMMENT '激战第2阶段奖励发放标志',
  `carnival1_box3` tinyint(4) DEFAULT '0' COMMENT '激战第3阶段奖励发放标志',
  `carnival1_box4` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival1_box5` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival2_score` bigint(20) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival2_box1` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival2_box2` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival2_box3` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival2_box4` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival2_box5` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival3_score` bigint(20) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival3_box1` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival3_box2` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival3_box3` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival3_box4` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  `carnival3_box5` tinyint(4) DEFAULT '0' COMMENT '废弃,没有意义',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '跨服大循环个人积分';

ALTER TABLE `space_war_user_score` 
ADD COLUMN `last_login_time` INT NULL DEFAULT 0 COMMENT '上一次玩家操作的日期,格式是yyyyMMdd' AFTER `score`;

alter table cross_new_lottery_rank
add column `last_update_rank_time` bigint NOT NULL DEFAULT '0' COMMENT '最近一次更新自己排名的时间戳，单位毫秒';


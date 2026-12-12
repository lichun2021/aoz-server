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

ALTER TABLE `cycle_group_act_kill_record` 
ADD COLUMN `ip_map` LONGTEXT NULL COMMENT '基于IP的重复次数记录' AFTER `value` ,
ADD COLUMN `dev_map` LONGTEXT NULL COMMENT '基于设备IP的重复次数记录' AFTER `ip_map` ;

ALTER TABLE `item_info` 
ADD COLUMN `expire_time` INT(11) NULL DEFAULT 0 COMMENT '道具过期时刻,单位是秒,如果大于0表示该字段有效' AFTER `count`;

ALTER TABLE `user_slaughter_carnival_activity` 
ADD COLUMN `ip_map` LONGTEXT NULL AFTER `finish_targets`,
ADD COLUMN `dev_map` LONGTEXT NULL AFTER `ip_map`;

ALTER TABLE `troop_info` 
ADD COLUMN `cross_carnival_id` BIGINT NULL DEFAULT 0 COMMENT '跨服激战活动id';

alter table user_new_lottery_activity
add column `last_update_rank_time` bigint NOT NULL DEFAULT '0' COMMENT '最近一次更新自己排名的时间戳，单位毫秒',
add column `local_mail_sent` tinyint NOT NULL DEFAULT '0' COMMENT '结束后是否发放了本服排名奖励',
add column `cross_mail_sent` tinyint NOT NULL DEFAULT '0' COMMENT '结束后是否发放了跨服排名奖励';

alter table payment_record
add column `lucky_coins` int NOT NULL DEFAULT '0' COMMENT '新转盘抽奖的代币礼包的硬币数',
add column `free_lucky_coins` int NOT NULL DEFAULT '0' COMMENT '新转盘抽奖的代币礼包的首充赠送的硬币数';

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

ALTER TABLE `alliance_boss_global_state` 
ADD COLUMN `increase_rate` INT(11) NULL DEFAULT -1 COMMENT '本期的加成数值' AFTER `final_wave_week_count`;

ALTER TABLE `user_dungeon_explorer_army`
    ADD COLUMN `titan_battle_info` varchar(1000) NULL COMMENT '泰坦战斗参与信息' AFTER `saved_soldier_map`;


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

ALTER TABLE `user_info_ext`
ADD column `gold_buy_titan_stamina_time` bigint(20) DEFAULT '0' COMMENT '黄金购买泰坦体力次数';

ALTER Table `alliance_raid_army` 
ADD COLUMN titan_battle_info varchar(1000) DEFAULT NULL COMMENT '战斗引擎需要战斗信息';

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
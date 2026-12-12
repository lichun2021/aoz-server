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

ALTER TABLE topic_info ADD fighter text NULL COMMENT '飞行单位';
ALTER TABLE topic_info ADD fighter_power varchar(500) DEFAULT '' NULL COMMENT '战力评价分享，战机细分评分' AFTER hero_power;

ALTER TABLE alliance_chat ADD fighter_power varchar(500) DEFAULT '' NULL COMMENT '战力评价分享，战机细分评分' AFTER hero_power;

ALTER TABLE user_power_stat ADD fighter int(11) DEFAULT 0 NULL;

ALTER TABLE user_power_record ADD fighter int(11) DEFAULT 0 NULL;

ALTER TABLE operate_power_log ADD fighter bigint(20) DEFAULT 0 NULL;

ALTER TABLE user_power_assess ADD fighter_power_type_1 BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型1，战机总等级';
ALTER TABLE user_power_assess ADD fighter_level_type_1 BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型1，战机总等级';
ALTER TABLE user_power_assess ADD fighter_power_type_2 BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型2，战机总阶级';
ALTER TABLE user_power_assess ADD fighter_level_type_2 BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型2，战机总阶级';
ALTER TABLE user_power_assess ADD fighter_power_type_3 BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型3，技能总等级';
ALTER TABLE user_power_assess ADD fighter_level_type_3 BIGINT(20) DEFAULT 0 NOT NULL COMMENT '战机评分类型3，技能总等级';

ALTER TABLE mail_spy_active ADD fighters text NULL;

ALTER TABLE troop_info ADD fighter_id bigint(20) DEFAULT 0 NULL AFTER soldiers;

ALTER TABLE alliance_raid_army ADD fighter_tech text NULL;
ALTER TABLE alliance_raid_army ADD fighter_battle_info text NULL;

ALTER TABLE alli_pve_troop_basic ADD fighter_id BIGINT(20) DEFAULT 0 NULL AFTER soldier;
ALTER TABLE alli_pve_troop_basic ADD fighter_advance_level int(11) DEFAULT 0 NULL AFTER fighter_id;

ALTER TABLE user_dungeon_explorer_army ADD fighter_id bigint(20) DEFAULT 0 NULL AFTER titan_battle_info;
ALTER TABLE user_dungeon_explorer_army ADD fighter_tech varchar(2000) NULL AFTER fighter_id;
ALTER TABLE user_dungeon_explorer_army ADD fighter_battle_info varchar(2000) NULL AFTER fighter_tech;
alter table user_dungeon_explorer_army add fighter_advance_level int default -1 null;


CREATE TABLE `expedition_war_fighter` (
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

CREATE TABLE `expedition_war_fighter_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) NOT NULL,
  `level` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE expedition_war_node_city ADD fighters text NULL AFTER title_effect;

ALTER TABLE expedition_war_troop ADD fighter_id bigint(20) DEFAULT 0 NULL AFTER soldiers;
ALTER TABLE expedition_war_troop ADD power int(11) DEFAULT 0 NULL;

CREATE TABLE `legend_war_fighter` (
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

CREATE TABLE `legend_war_fighter_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gid` int(11) NOT NULL,
  `level` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE mail_spy_active ADD fighters text NULL;

ALTER TABLE legend_war_node_city ADD fighters text NULL AFTER title_effect;

ALTER TABLE legend_war_troop ADD fighter_id bigint(20) DEFAULT 0 NULL AFTER soldiers;
ALTER TABLE legend_war_troop ADD power int(11) DEFAULT 0 NULL;

ALTER TABLE valley_formation ADD fighter_power int(11) DEFAULT 0 NULL;
ALTER TABLE valley_formation ADD fighter_battle_info varchar(2000) NULL;
alter table valley_formation add fighter_advance_level int default -1 null;

ALTER TABLE valley_war_node ADD fighter_power int(11) DEFAULT 0 NULL;
ALTER TABLE valley_war_node ADD fighter_battle_info varchar(2000) NULL;
alter table valley_war_node add fighter_advance_level int default -1 null;


ALTER TABLE valley_war_user ADD fighter_power int(11) DEFAULT 0 NULL;
ALTER TABLE valley_war_user ADD fighter_battle_info varchar(2000) NULL;
alter table valley_war_user add fighter_advance_level int default -1 null;

ALTER TABLE three_kingdom_defend_formation ADD fighter_power int(11) DEFAULT 0 NULL;
ALTER TABLE three_kingdom_defend_formation ADD fighter_battle_info varchar(2000) NULL;
alter table three_kingdom_defend_formation add fighter_advance_level int default -1 null;

ALTER TABLE three_kingdom_war_node ADD fighter_power int(11) DEFAULT 0 NULL;
ALTER TABLE three_kingdom_war_node ADD fighter_battle_info varchar(2000) NULL;
alter table three_kingdom_war_node add fighter_advance_level int default -1 null;

ALTER TABLE three_kingdom_war_user ADD fighter_power int(11) DEFAULT 0 NULL;
ALTER TABLE three_kingdom_war_user ADD fighter_battle_info varchar(2000) NULL;
alter table three_kingdom_war_user add fighter_advance_level int default -1 null;
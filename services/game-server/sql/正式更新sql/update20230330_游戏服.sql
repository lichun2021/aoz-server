alter table user_info_ext
    add royal_war_id bigint default 0 null;

alter table user_info_ext
    add royal_battle_field int default 0 null;

alter table user_info_ext
    add royal_war_x int default 0 null;

alter table user_info_ext
    add royal_war_y int default 0 null;

alter table user_info_ext
    add join_royal_war tinyint default 0 null;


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

ALTER TABLE `mail_pvp` 
ADD COLUMN `royal_war_id` BIGINT(20) NULL ,
ADD COLUMN `item_gid` INT(11) NULL ;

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

ALTER TABLE automatic_kill_monster ADD fighter_ids varchar(100) DEFAULT '' NULL AFTER soliders5;
ALTER TABLE fighter ADD next_name_reset_time int(11) DEFAULT 0 NULL AFTER last_reset_time;

alter table super_carnival_war_kill_log
    add titan_dmg double default 0 null,
    add warplane_dmg double default 0 null;

alter table space_war_kill_flag
    add titan_dmg double default 0 null,
    add warplane_dmg double default 0 null;
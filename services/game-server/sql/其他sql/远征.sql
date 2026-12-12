ALTER TABLE `user_info_ext` 
ADD COLUMN `expedition_war_id` bigint(20) DEFAULT '0' AFTER `legend_war_y`,
ADD COLUMN `expedition_war_x` int(10) DEFAULT '0' AFTER `expedition_war_id`,
ADD COLUMN `expedition_war_y` int(10) DEFAULT '0' AFTER `expedition_war_x`,
ADD COLUMN `init_expedition_war` tinyint(1) DEFAULT '0' AFTER `expedition_war_y`;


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
  `war_cate` int(11) NOT NULL DEFAULT '0',
  `war_type` int(11) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `loop_idx` bigint(20) NOT NULL DEFAULT '0',
  `battle_idx` bigint(20) NOT NULL DEFAULT '0',
  `value1` varchar(2000) DEFAULT NULL,
  `value2` varchar(2000) DEFAULT NULL,
  `value3` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `kingdom_info_expedition` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `king_id` bigint(20) NOT NULL,
  `king_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

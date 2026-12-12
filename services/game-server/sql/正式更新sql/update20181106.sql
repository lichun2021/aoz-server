ALTER TABLE `world_mission`
ADD COLUMN `target4` bigint(20) DEFAULT `0` AFTER `target3`,
ADD COLUMN `target5` bigint(20) DEFAULT `0` AFTER `target4`,
ADD COLUMN `target4_finishtime` int(11) DEFAULT `0` AFTER `target3_finishtime`,
ADD COLUMN `target5_finishtime` int(11) DEFAULT `0` AFTER `target4_finishtime`;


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

ALTER TABLE `hero_officer`
ADD COLUMN `hero_fight2` int(11) DEFAULT '0' AFTER `hero_fight1`,
ADD COLUMN `hero_fight3` int(11) DEFAULT '0' AFTER `hero_fight2`;
ALTER TABLE `world_mission`
ADD COLUMN `target4` bigint(20) DEFAULT NULL AFTER `target3`,
ADD COLUMN `target5` bigint(20) DEFAULT NULL AFTER `target4`,
ADD COLUMN `target4_finishtime` int(11) DEFAULT NULL AFTER `target3_finishtime`,
ADD COLUMN `target5_finishtime` int(11) DEFAULT NULL AFTER `target4_finishtime`;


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

CREATE TABLE `cycle_group_act_kill_record` (
  `user_id` bigint(20) NOT NULL,
  `num` int(11) DEFAULT NULL,
  `value` longtext,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `mail_co` 
ADD INDEX `send_time` (`send_time`),
DROP INDEX `id_unique` ;

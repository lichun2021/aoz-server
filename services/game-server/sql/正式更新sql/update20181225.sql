CREATE TABLE `operate_troop_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `losePower` bigint(20) DEFAULT '0',
  `raisePower` bigint(20) DEFAULT '0',
  `loseTroop` bigint(20) DEFAULT '0',
  `woundTroop` bigint(20) DEFAULT '0',
  `addTroop` bigint(20) DEFAULT '0',
  `dead1` bigint(20) DEFAULT '0',
  `dead2` bigint(20) DEFAULT '0',
  `dead3` bigint(20) DEFAULT '0',
  `dead4` bigint(20) DEFAULT '0',
  `dead5` bigint(20) DEFAULT '0',
  `dead6` bigint(20) DEFAULT '0',
  `dead7` bigint(20) DEFAULT '0',
  `dead8` bigint(20) DEFAULT '0',
  `dead9` bigint(20) DEFAULT '0',
  `dead10` bigint(20) DEFAULT '0',
  `dead11` bigint(20) DEFAULT '0',
  `wound1` bigint(20) DEFAULT '0',
  `wound2` bigint(20) DEFAULT '0',
  `wound3` bigint(20) DEFAULT '0',
  `wound4` bigint(20) DEFAULT '0',
  `wound5` bigint(20) DEFAULT '0',
  `wound6` bigint(20) DEFAULT '0',
  `wound7` bigint(20) DEFAULT '0',
  `wound8` bigint(20) DEFAULT '0',
  `wound9` bigint(20) DEFAULT '0',
  `wound10` bigint(20) DEFAULT '0',
  `wound11` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext`
ADD COLUMN `anonymous_send_gift` int(11) NOT NULL DEFAULT '0' AFTER `last_world_stage`;

ALTER TABLE `user_info_ext` 
ADD COLUMN `ban_sim` INT(11) NULL DEFAULT 0 AFTER `anonymous_send_gift`,
ADD COLUMN `ban_computer` INT(11) NULL DEFAULT 0 AFTER `ban_sim`,
ADD COLUMN `licu1` INT(11) NULL DEFAULT 0 AFTER `ban_computer`;
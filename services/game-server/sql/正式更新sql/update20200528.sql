CREATE TABLE `user_login_app_name` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `login_channel` varchar(1200) DEFAULT '',
  `app_name` varchar(1200) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_power_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `troop` bigint(20) DEFAULT '0',
  `building` bigint(20) DEFAULT '0',
  `academy_tech` bigint(20) DEFAULT '0',
  `defence` bigint(20) DEFAULT '0',
  `equip` bigint(20) DEFAULT '0',
  `pure` bigint(20) DEFAULT '0',
  `pet` bigint(20) DEFAULT '0',
  `badge` bigint(20) DEFAULT '0',
  `hero` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

ALTER TABLE `user_info` 
ADD COLUMN `food2` int(10) DEFAULT '0' AFTER `rareEarth`,
ADD COLUMN `oil2` int(10) DEFAULT '0' AFTER `food2`,
ADD COLUMN `iron2` int(10) DEFAULT '0' AFTER `oil2`,
ADD COLUMN `rareEarth2` int(10) DEFAULT '0' AFTER `iron2`;

ALTER TABLE `zombie_pet` 
ADD COLUMN `touch_intimacy_exp` INT NULL DEFAULT 0 AFTER `change_name_count`;

ALTER TABLE `zombie_pet` 
ADD COLUMN `level_explore_count` varchar(1000) DEFAULT '' AFTER `touch_intimacy_exp`;

CREATE TABLE `user_illegal_icon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `icon_id` bigint(20) DEFAULT NULL,
  `mojo` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

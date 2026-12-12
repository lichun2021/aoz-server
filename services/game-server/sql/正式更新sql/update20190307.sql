
CREATE TABLE `fade_card` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  `last_reward_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

ALTER TABLE `alliance_chat`
ADD COLUMN `hero_gid` int(11) DEFAULT '0' AFTER `equip_strength_lvl` ,
ADD COLUMN `hero_star` int(11) DEFAULT '0' AFTER `hero_gid`;

ALTER TABLE `topic_info`
ADD COLUMN `hero_gid` int(11) DEFAULT '0' AFTER `equip_strength_lvl` ,
ADD COLUMN `hero_star` int(11) DEFAULT '0' AFTER `hero_gid`;

ALTER TABLE `user_package_gift`
ADD COLUMN `layer` int(11) DEFAULT '0' AFTER `package_name`;

CREATE TABLE `mail_rank_icon_box` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `rank` int(11) NOT NULL DEFAULT '0',
  `rank_type` int(11) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `mail_alliance_daily_boss_user_rank` 
ADD COLUMN `damage_threshold` INT(11) NULL DEFAULT 0 AFTER `gid`;

CREATE TABLE `mail_alliance_daily_boss_win` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `boss_index` int(11) NOT NULL DEFAULT '0',
  `gid` int(11) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `rank_data` varchar(5000) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

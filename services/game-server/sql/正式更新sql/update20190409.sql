ALTER TABLE `user_hotsale`
ADD COLUMN `item_id` int(10) DEFAULT '0' AFTER `bought_count`;

ALTER TABLE `user_info` 
ADD COLUMN `register_ip_country` VARCHAR(10) NULL AFTER `country_code`,
ADD COLUMN `ip_country` VARCHAR(10) NULL AFTER `register_ip_country`;

ALTER TABLE `user_info_ext` 
ADD COLUMN `sync_afinfo` TINYINT NULL DEFAULT 0 AFTER `last_package_pop_time`;

CREATE TABLE `user_info_af` (
  `user_id` bigint(20) NOT NULL,
  `create_time` int(11) DEFAULT NULL,
  `appsflyer_device_id` varchar(100) DEFAULT NULL,
  `media_source` varchar(100) DEFAULT NULL,
  `platform` varchar(100) DEFAULT NULL,
  `af_channel` varchar(100) DEFAULT NULL,
  `agency` varchar(1000) DEFAULT NULL,
  `advertising_id` varchar(100) DEFAULT NULL,
  `idfa` varchar(100) DEFAULT NULL,
  `valid` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `alli_battle_flag_user`
ADD COLUMN  `winer_rewards` varchar(1000) DEFAULT '' AFTER `settle`,
ADD COLUMN  `loser_rewards` varchar(1000) DEFAULT '' AFTER `winer_rewards`,
ADD COLUMN  `diff_rewards` varchar(1000) DEFAULT '' AFTER `loser_rewards`;


ALTER TABLE `alliance_chat`
ADD COLUMN  `abct` int(11) DEFAULT '0' AFTER `hero_star`,
ADD COLUMN  `abcs1` varchar(100) DEFAULT '' AFTER `abct`,
ADD COLUMN  `gif` int(10) DEFAULT '0' AFTER `abcs1`;


CREATE TABLE `alli_battle_appointment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `atk` varchar(1000) DEFAULT '',
  `def` varchar(1000) DEFAULT '',
  `send` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `mail_alli_battle_appointment` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT '0',
  `atk` varchar(1000) DEFAULT '',
  `def` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_gif_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `gif` int(5) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `gif` (`gif`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;




update user_hotsale set item_id = 1 where gid = 67239983 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 2 where gid = 67698775 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 3 where gid = 67698729 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 4 where gid = 67240179 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 5 where gid = 67240022 and level = 3 and activity_id = 1579;
update user_hotsale set item_id = 6 where gid = 67240177 and level = 2 and activity_id = 1579;
update user_hotsale set item_id = 7 where gid = 67239974 and level = 3 and activity_id = 1579;
update user_hotsale set item_id = 8 where gid = 67239999 and level = 1 and activity_id = 1579;
update user_hotsale set item_id = 9 where gid = 67240128 and level = 1 and activity_id = 1579;
update user_hotsale set item_id = 10 where gid = 67240126 and level = 6 and activity_id = 1579;
update user_hotsale set item_id = 11 where gid = 67240178 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 12 where gid = 67239971 and level = 2 and activity_id = 1579;
update user_hotsale set item_id = 13 where gid = 67240183 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 14 where gid = 67240182 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 15 where gid = 67240181 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 16 where gid = 67240191 and level = 3 and activity_id = 1579;
update user_hotsale set item_id = 18 where gid = 67240191 and level = 2 and activity_id = 1579;
update user_hotsale set item_id = 20 where gid = 67240022 and level = 1 and activity_id = 1579;
update user_hotsale set item_id = 21 where gid = 67240110 and level = 4 and activity_id = 1579;
update user_hotsale set item_id = 22 where gid = 67240092 and level = 4 and activity_id = 1579;
update user_hotsale set item_id = 23 where gid = 67436554 and level = 0 and activity_id = 1579;
update user_hotsale set item_id = 24 where gid = 67436553 and level = 0 and activity_id = 1579;




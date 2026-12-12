ALTER TABLE `user_pve` 
ADD COLUMN `challenge_lvl` int(10) DEFAULT '-2' AFTER `rem_kill_time_map`,
ADD COLUMN `challenge_power` bigint(20) DEFAULT '0' AFTER `challenge_lvl`;


CREATE TABLE `mail_user_presidentpackage` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `topic_info` ADD COLUMN `president_package_id` int(11) DEFAULT '0' AFTER `city_war_point`;


CREATE TABLE `kingdom_president_package` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `message` varchar(500) DEFAULT NULL,
  `chat_id` bigint(20) DEFAULT NULL,
  `package_gid` int(11) DEFAULT NULL,
  `package_level` int(11) DEFAULT NULL,
  `left_count` int(11) DEFAULT NULL,
  `data` varchar(5000) DEFAULT NULL,
  `invalid` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `finish_time` (`finish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `mail_spy_active` 
ADD COLUMN `equips` text AFTER `heros`;

ALTER TABLE `space_war_reward_flag` 
ADD INDEX `send` (`send` ASC);



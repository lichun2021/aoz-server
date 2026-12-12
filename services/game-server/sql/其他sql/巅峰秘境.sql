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




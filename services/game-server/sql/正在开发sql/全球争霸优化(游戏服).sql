
CREATE TABLE `expedition_war_prepare_game_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL,
  `season_idx` bigint(20) NOT NULL,
  `loop_idx` bigint(20) NOT NULL,
  `war_type` int(10) NOT NULL,
  `status` varchar(500) NOT NULL DEFAULT '',
  `alliance_status` varchar(500) NOT NULL DEFAULT '',
  `count` varchar(500) NOT NULL DEFAULT '',
  `pay_gids` varchar(1000) NOT NULL DEFAULT '',
  `thumb_user` varchar(5000) NOT NULL DEFAULT '',
  `finish` tinyint(4) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `expedition_war_prepare_game_alliance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL,
  `season_idx` bigint(20) NOT NULL,
  `loop_idx` bigint(20) NOT NULL,
  `war_type` int(10) NOT NULL,
  `donate_user` varchar(5000) NOT NULL DEFAULT '',
  `pay_user` varchar(5000) NOT NULL DEFAULT '',
  `thumb_user` varchar(5000) NOT NULL DEFAULT '',
  `score` int(10) NOT NULL DEFAULT 0,
  `skill_use_time_fight1` int(10) NOT NULL DEFAULT 0,
  `skill_use_time_fight2` int(10) NOT NULL DEFAULT 0,
  `skill_use_time_fight3` int(10) NOT NULL DEFAULT 0,
  `skill_next_expire_time` bigint(20) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `alliance_war` (alliance_id, war_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `expedition_war_prepare_mail` (
  `id` bigint(20) NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `expedition_war_prepare_game` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL,
  `season_idx` bigint(20) NOT NULL,
  `loop_idx` bigint(20) NOT NULL,
  `war_type` int(10) NOT NULL,
  `prepare_reward_finish` tinyint(4) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `activity_war` (activity_id, war_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `expedition_war_item` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT NULL,
   `count` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user` (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
CREATE TABLE `user_push_callback` (
  `id` bigint(20) NOT NULL,
  `push_day` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_ai_invite` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(5) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ;

CREATE TABLE `alliance_ai_invite_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `pre_member_num` int(11) DEFAULT NULL,
  `pre_score` int(11) DEFAULT NULL,
  `language_invites` varchar(2000) DEFAULT NULL,
  `language_joins` varchar(2000) DEFAULT NULL,
  `other_invites` varchar(2000) DEFAULT NULL,
  `other_joins` varchar(2000) DEFAULT NULL,
  `invite_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `user_stage_task`
ADD COLUMN `conf_version` int(11) DEFAULT '0';

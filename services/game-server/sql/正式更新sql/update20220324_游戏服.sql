CREATE TABLE `group_purchasing_user_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `user_id` bigint(20) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT '0' COMMENT '绑定联盟，未绑定是0',
   `score` int(11) DEFAULT '0',
   `status` varchar(45) DEFAULT NULL,
   `lottery` varchar(10) DEFAULT NULL,
   `alliance_pay` tinyint(4) DEFAULT '0',
   `server_pay` tinyint(4) DEFAULT '0',
   `lottery_reward` tinyint(4) DEFAULT '0',
   `guide` tinyint(4) DEFAULT '0',
   `alli_noti` tinyint(4) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_user` (`act_id`,`user_id`),
   KEY `user` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `group_purchasing_alliance_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `act_id` bigint(20) DEFAULT NULL,
   `alliance_id` bigint(20) DEFAULT NULL,
   `score` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `act_alli` (`act_id`,`alliance_id`) USING BTREE,
   KEY `alli` (`alliance_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `kingdom_buff` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `gid` int(11) DEFAULT NULL COMMENT 'buff的gid',
   `level` int(11) DEFAULT NULL,
   `expire_time` bigint(20) DEFAULT NULL COMMENT 'buff结束时间，单位是毫秒',
   `default_skin` tinyint(4) DEFAULT NULL COMMENT '是否是当前生效的皮肤',
   PRIMARY KEY (`id`),
   UNIQUE KEY `gid` (`gid`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_group_purchasing` (
   `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
   `user_id` bigint(20) NOT NULL COMMENT '玩家id',
   `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
   `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
   `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
   `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
   `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
   `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
   `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
   `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
   `notice_type` int(5) DEFAULT '0',
   `rank_index` int(11) DEFAULT '0',
   `score` int(11) DEFAULT '0',
   `title_text` varchar(100) DEFAULT NULL,
   `content_text` varchar(500) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_user_team_racing_rank_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 ALTER TABLE `team_racing_activity_state`
 ADD COLUMN `is_send_user_score_rank_rwds` INT(11) NULL DEFAULT 0 AFTER `is_clear_apply_request`;

 CREATE TABLE `mail_user_team_racing_top_ten` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `sender` bigint(20) NOT NULL,
   `receiver` bigint(20) NOT NULL,
   `mail_type` int(5) NOT NULL,
   `title` bigint(20) NOT NULL DEFAULT '0',
   `content` bigint(20) NOT NULL DEFAULT '0',
   `reward` varchar(5000) DEFAULT NULL,
   `send_time` int(10) DEFAULT '0',
   `activity_id` bigint(20) DEFAULT '0',
   `activity_type` int(5) DEFAULT '0',
   `loc_user` bigint(20) DEFAULT '0',
   `value1` int(5) DEFAULT '0',
   `value2` int(5) DEFAULT '0',
   `value3` int(5) DEFAULT '0',
   `value4` int(5) DEFAULT '0',
   `user_id` bigint(20) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;


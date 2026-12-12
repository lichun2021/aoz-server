
CREATE TABLE `user_surprisebox_new_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `open_gate` tinyint(4) DEFAULT NULL,
  `jump` tinyint(4) DEFAULT NULL,
  `last_reward_time` bigint(20) DEFAULT NULL,
  `status` varchar(500) DEFAULT NULL,
  `count` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `surprise_box_new_mail` (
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
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_et_node` ADD COLUMN `show_power` INT(11) DEFAULT 0 NULL AFTER `star`;
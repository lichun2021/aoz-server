CREATE TABLE `activation_code` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `code` varchar(20) NOT NULL,
  `code_type` int(10) unsigned NOT NULL,
  `status` int(10) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `type` int(10) unsigned NOT NULL,
  `name` varchar(200) DEFAULT NULL,
  `description` varchar(4000) DEFAULT NULL,
  `begin_time` bigint(20) unsigned NOT NULL,
  `end_time` bigint(20) unsigned NOT NULL,
  `last_change_time` bigint(20) DEFAULT '0',
  `visible` tinyint(4) DEFAULT '1',
  `ind` int(10) DEFAULT '0',
  `status` int(5) NOT NULL,
  `file_name` varchar(100) DEFAULT NULL,
  `random_file_name` varchar(45) DEFAULT NULL,
  `preview_time` bigint(20) DEFAULT '0',
  `endview_time` bigint(20) DEFAULT '0',
  `is_notice` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `activity_data` (
  `activity_id` int(10) NOT NULL,
  `xml_data` mediumblob NOT NULL,
  `last_change_time` bigint(20) NOT NULL,
  `enable` int(11) DEFAULT '1',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_rule` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) unsigned NOT NULL,
  `gift_package` bigint(20) unsigned NOT NULL,
  `value1` varchar(2000) DEFAULT NULL,
  `value2` varchar(2000) DEFAULT NULL,
  `value3` varchar(2000) CHARACTER SET utf8 COLLATE utf8_bin DEFAULT NULL,
  `value4` varchar(2000) DEFAULT NULL,
  `value5` varchar(2000) DEFAULT NULL,
  `value6` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_server` (
  `id` int(11) unsigned NOT NULL AUTO_INCREMENT,
  `activity_id` int(11) NOT NULL,
  `server_id` int(11) unsigned NOT NULL,
  `enable` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user1` (`activity_id`),
  KEY `user2` (`server_id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `ban_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `ban_type` int(11) NOT NULL,
  `authKey` varchar(100) DEFAULT NULL,
  `device_id` varchar(100) DEFAULT NULL,
  `end_time` int(11) DEFAULT NULL,
  `name` varchar(100) DEFAULT NULL,
  `ip` varchar(100) DEFAULT NULL,
  `server_id` int(11) DEFAULT '0',
  `ban_chat_type` int(11) DEFAULT '-1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

CREATE TABLE `charge_activity_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `account_id` bigint(20) DEFAULT NULL,
  `activity_id` int(11) DEFAULT NULL,
  `sub_type` int(11) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `self_invite_code` varchar(100) DEFAULT NULL,
  `friend_invite_code` varchar(100) DEFAULT NULL,
  `invite_count` int(11) DEFAULT NULL,
  `finish_count` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `account` (`account_id`,`activity_id`,`sub_type`),
  UNIQUE KEY `self_invite_code` (`self_invite_code`,`activity_id`),
  KEY `friend_invite_code` (`friend_invite_code`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `charge_mobile_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `account_id` bigint(20) DEFAULT NULL,
  `activity_id` int(11) DEFAULT NULL,
  `sub_type` int(11) DEFAULT NULL,
  `amount` int(11) DEFAULT '0',
  `mobile` varchar(100) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT '0',
  `last_retry_time` bigint(20) DEFAULT '0',
  `retry_count` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `account` (`account_id`,`activity_id`,`sub_type`),
  UNIQUE KEY `mobile` (`mobile`,`activity_id`,`sub_type`),
  UNIQUE KEY `userid` (`user_id`,`activity_id`,`sub_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `code_type` (
  `code_type` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `exchange_count` int(10) unsigned NOT NULL DEFAULT '1',
  `servers` varchar(1000) DEFAULT NULL,
  `min_level` int(10) unsigned NOT NULL DEFAULT '0',
  `max_level` int(10) DEFAULT NULL,
  `earlist_create_time` int(10) DEFAULT NULL,
  `latest_create_time` int(10) unsigned NOT NULL DEFAULT '0',
  `channel` varchar(45) NOT NULL DEFAULT '',
  `begin_time` bigint(20) unsigned NOT NULL DEFAULT '0',
  `end_time` bigint(20) unsigned NOT NULL DEFAULT '0',
  `rewards` varchar(1000) NOT NULL DEFAULT '',
  `serise` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`code_type`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `con_test` (
  `a` char(1) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `gift_package` (
  `id` bigint(10) NOT NULL AUTO_INCREMENT,
  `rewards` varchar(1000) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `level` int(6) DEFAULT '0',
  `type` int(6) DEFAULT '0',
  `description` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `instance_score_new` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `level_id` int(10) DEFAULT NULL,
  `star` smallint(6) DEFAULT NULL,
  `first_reward1` tinyint(4) DEFAULT '0',
  `first_reward2` tinyint(4) DEFAULT '0',
  `first_reward3` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`user_id`,`level_id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mod_chat_mail` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `sender_info` varchar(1000) DEFAULT NULL,
  `receiver_info` varchar(1000) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `is_sender_mod` tinyint(3) unsigned NOT NULL,
  `is_receiver_mod` tinyint(3) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mod_chat_mail_sync` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `sender_info` varchar(1000) DEFAULT NULL,
  `receiver_info` varchar(1000) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `is_sender_mod` tinyint(3) unsigned NOT NULL,
  `is_receiver_mod` tinyint(3) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mod_mail_text` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `language` int(10) unsigned NOT NULL,
  `text` text NOT NULL,
  `type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mod_user_online` (
  `user_id` bigint(20) unsigned NOT NULL,
  `server_id` int(10) unsigned NOT NULL,
  `simple` varchar(1000) NOT NULL,
  `online` tinyint(3) unsigned NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `payback_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` int(11) DEFAULT NULL,
  `title` varchar(100) DEFAULT NULL,
  `normal_desc` varchar(500) DEFAULT NULL,
  `lastday_desc` varchar(500) DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `day_count` int(11) DEFAULT NULL,
  `server_list` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `pns` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `category` int(11) DEFAULT NULL,
  `desc` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `pns_content` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `zh_CN` varchar(2000) DEFAULT NULL,
  `zh_TW` varchar(2000) DEFAULT NULL,
  `en_US` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `pns_title` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `zh_CN` varchar(2000) DEFAULT NULL,
  `zh_TW` varchar(2000) DEFAULT NULL,
  `en_US` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `sensitive_word` (
  `content` varchar(20) NOT NULL COMMENT '内容',
  `status` smallint(4) DEFAULT '0'
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `server_loop_open_time` (
  `server_id` int(10) unsigned NOT NULL,
  `open_time` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `signin_reward` (
  `id` int(255) NOT NULL,
  `rewards` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `system_mail` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `server_id` varchar(500) DEFAULT NULL,
  `end_time` bigint(20) unsigned NOT NULL,
  `receiver_id` varchar(400) DEFAULT NULL,
  `rewards` varchar(400) NOT NULL,
  `is_popup` tinyint(3) unsigned NOT NULL,
  `begin_time` bigint(20) unsigned NOT NULL,
  `client_url` varchar(100) DEFAULT NULL,
  `client_version` varchar(100) DEFAULT NULL,
  `android_client_url` varchar(500) DEFAULT NULL,
  `android_client_version` varchar(45) DEFAULT NULL,
  `ios_client_url` varchar(500) DEFAULT NULL,
  `ios_client_version` varchar(45) DEFAULT NULL,
  `web_client_url` varchar(500) DEFAULT NULL,
  `web_client_version` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `system_mail_l10n` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `mail_id` bigint(20) unsigned NOT NULL,
  `language_code` varchar(40) NOT NULL,
  `title` varchar(300) NOT NULL,
  `content` varchar(4000) NOT NULL,
  `sender_name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `system_notification` (
  `id` int(11) NOT NULL,
  `begin_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `contents` varchar(4000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `system_ticker_notice` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` int(11) NOT NULL,
  `count` int(11) DEFAULT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `target_time` bigint(20) DEFAULT NULL,
  `content` varchar(4000) DEFAULT NULL,
  `server_id` varchar(4000) DEFAULT NULL,
  `interval` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `user_activation_code` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL DEFAULT '0',
  `code_type` int(10) unsigned NOT NULL DEFAULT '0',
  `count` int(10) unsigned NOT NULL DEFAULT '1',
  `serise` int(10) unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `whitelist` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `device_id` varchar(100) DEFAULT NULL,
  `ip` varchar(45) DEFAULT NULL,
  `name` varchar(45) DEFAULT NULL,
  `audit` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

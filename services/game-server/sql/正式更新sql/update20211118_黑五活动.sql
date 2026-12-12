CREATE TABLE `user_connect_line_task_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `tasks` varchar(4000) DEFAULT NULL,
  `last_login_day` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `user_connect_line_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `task_ids` varchar(4000) DEFAULT NULL,
  `states` varchar(1000) DEFAULT NULL,
  `lvl_rwds` varchar(256) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8;


CREATE TABLE `user_big_hit_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `hit_num` int(11) DEFAULT '0',
  `hit_mojo` int(11) DEFAULT '0',
  `buy_status` int(11) DEFAULT '0',
  `take_reward_status` int(11) DEFAULT '0',
  `tasks` varchar(2000) DEFAULT NULL,
  `last_login_day` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `user_cumu_login_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL COMMENT '第一次参与活动时间',
  `buy_status` int(11) DEFAULT '0',
  `take_free_reward_status` int(11) DEFAULT '0',
  `take_paid_reward_status` int(11) DEFAULT '0',
  `cumu_days` int(11) DEFAULT '0',
  `free_cumu_days` int(11) DEFAULT '0',
  `free_login_time` int(11) DEFAULT '0',
  `paied_login_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_big_hit_auto_get_reward` (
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

CREATE TABLE `mail_connect_line_auto_get_reward` (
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




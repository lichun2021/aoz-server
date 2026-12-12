CREATE TABLE `user_accl_task_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `tasks` varchar(4000) DEFAULT NULL,
  `last_login_day` int(11) DEFAULT NULL,
  `cur_stage` int(11) DEFAULT '1',
  `last_stage` int(11) DEFAULT '1',
  `start` int(11) DEFAULT '0',
  `end` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `actid_idx` (`act_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;


CREATE TABLE `user_accl_line_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `task_ids` varchar(4000) DEFAULT NULL,
  `states` varchar(1000) DEFAULT NULL,
  `lvl_rwds` varchar(256) DEFAULT NULL,
  `star_num` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `user_act_collection_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `enter_time` bigint(20) NOT NULL,
  `sub_start_time` varchar(1024) DEFAULT NULL,
  `sub_act_data` varchar(1024) DEFAULT NULL,
  `sub_end_time` varchar(1024) DEFAULT NULL,
  `end_time` int(11) DEFAULT NULL,
  `final_rwd_state` int(11) DEFAULT NULL,
  `last_pop_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `actid_idx` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;




CREATE TABLE `user_ac_cumu_login_act` (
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
  `start` int(11) DEFAULT '0',
  `end` int(11) DEFAULT '0',
  `can_buy_end` int(11) DEFAULT '0',
  `take_free_end` int(11) DEFAULT '0',
  `can_take_paid_rwd_end` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `mail_act_collection` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='活动合集未领奖励补发邮件';

CREATE TABLE `mail_accl_auto_take_reward` (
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
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;




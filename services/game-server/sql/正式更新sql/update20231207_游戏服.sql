
CREATE TABLE `user_web_payment_monthly_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `web_login_reward` tinyint(4) DEFAULT NULL,
  `web_purchase_reward` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_invitation_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `current_point` int(10) DEFAULT NULL,
  `reward_point` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_invitation_record` (
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `invite_by_user_id` bigint(20) DEFAULT NULL,
  `processed` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `activity_processed` (`activity_id`,`processed`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_invitation_by_info` (
  `user_id` bigint(20) NOT NULL,
  `invite_by_user_code` varchar(100) DEFAULT NULL,
  `invite_by_user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
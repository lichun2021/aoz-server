CREATE TABLE `user_continue_pay_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `days` int(11) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `cur_pay` int(11) DEFAULT '0',
  `max_pay` int(11) DEFAULT '0',
  `reward_time` bigint(20) DEFAULT '0',
  `reward_day` int(10) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;


ALTER TABLE `user_info_ext`
ADD COLUMN sso_user_id bigint(20) NOT NULL DEFAULT '0'  AFTER `sync_afinfo`,
ADD COLUMN sso_server_id int(11) NOT NULL DEFAULT '0'  AFTER `sso_user_id`;


CREATE TABLE `troop_info_delete` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `troop_id` bigint(20) NOT NULL,
  `date_id` int(11) NOT NULL DEFAULT '0',
  `server_id` int(11) NOT NULL DEFAULT '0',
  `delete_time` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `troop_id` (`troop_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

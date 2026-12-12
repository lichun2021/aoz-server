CREATE TABLE `user_login_code_err` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `device_id` varchar(1000) DEFAULT NULL,
  `date_id` int(11) DEFAULT '0',
  `err_num` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_safe_code` (
  `user_id` bigint(20) NOT NULL,
  `use_safe_code` tinyint(1) DEFAULT '0',
  `safe_code_id` int(10) DEFAULT '0',
  `safe_code` varchar(1000) NOT NULL,
  `login_code` varchar(1000) NOT NULL,
  `safe_device` varchar(1000) NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_safe_code_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `tag_desc` varchar(1000) NOT NULL,
  `tag_device` varchar(1000) NOT NULL,
  `tag_ip` varchar(1000) NOT NULL,
  `tag_idfa` varchar(1000) NOT NULL,
  `tag_google_id` varchar(1000) NOT NULL,
  `safe_code_id` int(1) DEFAULT '0',
  `safe_code` varchar(1000) NOT NULL,
  `login_code` varchar(1000) NOT NULL,
  `safe_device` varchar(1000) NOT NULL,
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

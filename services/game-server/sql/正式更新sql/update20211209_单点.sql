CREATE TABLE `user_account_sms` (
  `user_id` bigint(20) NOT NULL,
  `phone` varchar(45) DEFAULT '',
  `vertify_code` varchar(45) DEFAULT '',
  `expire_time` int(10) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `merge_realm_sms` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `phone` varchar(1000) NOT NULL,
  `vertify_code` varchar(1000) NOT NULL,
  `create_time` bigint(20) unsigned NOT NULL,
  `expire_time` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
CREATE TABLE `user_oaid` (
  `user_id` bigint(20) NOT NULL,
  `oaid` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `oaid` (`oaid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `douyin_user_sms` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `phone` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `vertify_code` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `create_time` bigint(20) unsigned NOT NULL,
  `expire_time` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `phone` (`phone`),
  KEY `create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;
CREATE TABLE `douyin_user` (
  `user_id` bigint(20) NOT NULL,
  `mobile` varchar(20) DEFAULT NULL,
  `oaid` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  KEY `aid_mobile` (`oaid`,`mobile`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8
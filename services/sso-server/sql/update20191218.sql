CREATE TABLE `user_account_ext` (
  `user_id` bigint(20) NOT NULL,
  `level5_timestamp` bigint(20) DEFAULT '0',
  `level5_costtime` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

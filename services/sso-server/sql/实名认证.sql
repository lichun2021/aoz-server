CREATE TABLE `inherit_bind_idcard` (
  `user_id` bigint(20) NOT NULL,
  `inherit_user_id` bigint(20) NOT NULL,
  `inherit_status` int(11) NOT NULL,
  `inherit_pi` varchar(100) NOT NULL,
  PRIMARY KEY (`user_id`),
  KEY `inherit_user_id` (`inherit_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8
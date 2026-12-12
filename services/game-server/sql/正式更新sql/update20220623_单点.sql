CREATE TABLE `destroy_ios_leave_log` (
  `destroy_user_id` bigint(20) NOT NULL,
  `destroy_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`destroy_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
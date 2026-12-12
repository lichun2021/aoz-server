CREATE TABLE `user_first_pay_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `payment_type` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_continue_acc_payment_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `total_mojo` int(10) unsigned NOT NULL,
  `mojo_reward` varchar(1000) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `u_act` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


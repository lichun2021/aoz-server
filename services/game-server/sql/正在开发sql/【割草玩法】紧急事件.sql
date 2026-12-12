CREATE TABLE `user_unrivaled_emergency_event` (
  `user_id` bigint(20) NOT NULL,
  `current_event_id` int(11) DEFAULT NULL,
  `event_status` varchar(2000) DEFAULT NULL,
  `event_accumulate_reward` varchar(2000) DEFAULT NULL,
  `last_refresh_time` bigint(20) DEFAULT NULL,
  `left_count` int(10) DEFAULT NULL,
  `last_count_reset_time` bigint(20) DEFAULT NULL,
  `is_running` bigint(20) DEFAULT 0,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
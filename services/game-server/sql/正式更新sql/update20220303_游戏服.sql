CREATE TABLE `rally_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `rally_id` bigint(20) DEFAULT NULL,
  `rally_leader_id` bigint(20) DEFAULT NULL,
  `rally_leader_pos` bigint(20) DEFAULT NULL,
  `rally_soldier_num` bigint(20) DEFAULT NULL,
  `rally_target_id` bigint(20) DEFAULT NULL,
  `rally_target_build` bigint(20) DEFAULT NULL,
  `rally_target_pos` bigint(20) DEFAULT NULL,
  `rally_target_reinforce` bigint(20) DEFAULT NULL,
  `rally_start_time` bigint(20) DEFAULT NULL,
  `rally_cancel_time` bigint(20) DEFAULT NULL,
  `rally_type` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_transport_limit` (
  `user_id` BIGINT (20) NOT NULL,
  `assist_count` INT (11) DEFAULT 0 COMMENT '援助他人次数',
  `assist_me_count` INT (11) DEFAULT 0 COMMENT '被援助次数',
  `update_time` BIGINT (20) DEFAULT 0 COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
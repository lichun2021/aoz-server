CREATE TABLE `user_stage_task_new` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `task_id` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `cur_val` bigint(20) DEFAULT NULL,
  `guide` tinyint(1) DEFAULT NULL,
  `task_r` tinyint(1) DEFAULT NULL,
  `group_r` tinyint(1) DEFAULT NULL,
  `conf_version` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `task_id` (`task_id`) USING BTREE,
  KEY `group_id` (`group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_stage_task_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `init_state` int(11) DEFAULT NULL,
  `task_type` int(11) DEFAULT NULL,
  `record` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info` 
ADD COLUMN `finish_alliance_move_city` int(10) DEFAULT '0' AFTER `never_join_alliance`;


CREATE TABLE `user_stage_task_bk2` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `task_id` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `cur_val` bigint(20) DEFAULT NULL,
  `tar_val` bigint(20) DEFAULT NULL,
  `guide` tinyint(1) DEFAULT NULL,
  `task_r` tinyint(1) DEFAULT NULL,
  `group_r` tinyint(1) DEFAULT NULL,
  `conf_version` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

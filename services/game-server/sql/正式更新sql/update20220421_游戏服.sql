CREATE TABLE `user_activity_pop_panel` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '角色ID',
  `activity_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '活动ID',
  `enter_time` BIGINT(20) UNSIGNED NOT NULL COMMENT '参与活动时间',
  `related_id` BIGINT(20) NOT NULL COMMENT '关联ID',
  `pop_day_times` INT(11) DEFAULT '0' COMMENT '固定一天弹一次,这个字段记录弹出的天数',
  `pop_last_time` BIGINT(20) DEFAULT '0' COMMENT '最后一次弹出的时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_uid_aid_rid` (`user_id`,`activity_id`,`related_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;
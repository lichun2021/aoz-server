CREATE TABLE `user_update_version_activity` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '角色ID',
  `activity_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '活动ID',
  `enter_time` BIGINT(20) UNSIGNED NOT NULL COMMENT '参与活动时间',
  `version_info` VARCHAR(200) DEFAULT NULL COMMENT '领奖时的版本信息',
  `reward_time` BIGINT(20) DEFAULT '0' COMMENT '领奖时间',
  `reward_state` INT(11) NOT NULL DEFAULT '0' COMMENT '0:未领奖;1:已领奖',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uid` (`user_id`,`activity_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `aid` (`activity_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_update_version_act_reward` (
  `id`          BIGINT(20)     NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT(20)     NOT NULL,
  `sender`      BIGINT(20)     NOT NULL,
  `receiver`    BIGINT(20)     NOT NULL,
  `mail_type`   INT(5)         NOT NULL,
  `send_time`   INT(10)        NOT NULL DEFAULT '0',
  `title`       BIGINT(20)              DEFAULT '0',
  `content`     BIGINT(20)              DEFAULT '0',
  `reward`      VARCHAR(1000)           DEFAULT NULL,
  `activity_id` BIGINT(20)     NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;
CREATE TABLE `user_pop_panel_suit_activity` (
    `id`          BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
    `user_id`     BIGINT(20) UNSIGNED NOT NULL COMMENT '角色ID',
    `activity_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '活动ID',
    `enter_time`  BIGINT(20) UNSIGNED NOT NULL COMMENT '参与活动时间',
    `suit_parts`  VARCHAR(200) DEFAULT NULL COMMENT '套装部件gid',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_uid_aid` (`user_id`, `activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8
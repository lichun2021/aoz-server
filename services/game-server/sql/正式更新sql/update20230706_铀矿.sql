CREATE TABLE `dungeon_explorer_activity_cross_state`
(
    `id`              BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `activity_id`     BIGINT(20)          NOT NULL DEFAULT '0',
    `period`          INT(11)             NOT NULL DEFAULT '0' COMMENT '期数',
    `init_group_time` BIGINT(20)          NOT NULL DEFAULT '0' COMMENT '初始化本期分组的时间',
    PRIMARY KEY (`id`),
    KEY `idx_act_pid` (`activity_id`, `period`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;
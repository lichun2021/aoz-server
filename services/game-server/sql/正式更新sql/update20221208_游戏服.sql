CREATE TABLE `user_collect_hero_act`
(
    `id`           BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
    `user_id`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
    `activity_id`  BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `enter_time`   BIGINT(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
    `end_time`     INT(11)             DEFAULT '0' COMMENT '活动结束时间',
    `complete`     VARCHAR(100)        DEFAULT NULL COMMENT '已完成的分组',
    `group_reward` VARCHAR(100)        DEFAULT NULL COMMENT '已领取的奖励',
    `reward`       VARCHAR(100)        DEFAULT NULL COMMENT '收集所有副官后的奖励、完成所有计划后的奖励',
    `mail`         TINYINT(4)          DEFAULT '0' COMMENT '是否补发奖励',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_aid` (`user_id`, `activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='特别行动';

CREATE TABLE `user_collect_hero_act_task`
(
    `id`          BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) UNSIGNED NOT NULL DEFAULT '0',
    `activity_id` BIGINT(20) UNSIGNED NOT NULL DEFAULT '0',
    `task_id`     INT(11)             NOT NULL DEFAULT '0' COMMENT '任务ID',
    `progress`    VARCHAR(200)                 DEFAULT NULL COMMENT '任务进度',
    `reward`      VARCHAR(200)                 DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `unique` (`user_id`, `activity_id`, `task_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='特别行动-任务';

CREATE TABLE `mail_collect_hero_act`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL,
    `sender`      BIGINT(20) NOT NULL,
    `receiver`    BIGINT(20) NOT NULL,
    `mail_type`   INT(5)     NOT NULL,
    `send_time`   INT(10)    NOT NULL DEFAULT '0',
    `title`       BIGINT(20)          DEFAULT '0',
    `content`     BIGINT(20)          DEFAULT '0',
    `reward`      VARCHAR(1000)       DEFAULT NULL,
    `activity_id` BIGINT(20) NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `user_id` (`user_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='特别行动-补发奖励';
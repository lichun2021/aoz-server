ALTER TABLE `automatic_kill_monster_log` ADD COLUMN `ext_state` INT(10) DEFAULT 0 NOT NULL AFTER `monster_lv`;
ALTER TABLE `automatic_kill_monster_log_gmt` ADD COLUMN `ext_state` INT(10) DEFAULT 0 NOT NULL AFTER `monster_lv`;

ALTER TABLE `topic_info`
ADD COLUMN `give_flower` varchar(500) NULL DEFAULT '' AFTER `fighter`,
ADD COLUMN `type` int(11) DEFAULT '0' COMMENT '话题类型';

alter table hero_officer
    add hero_training3 int default 0 null;

CREATE TABLE `user_fifth_anniversary_give_flower_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `task_level` int(11) DEFAULT NULL,
  `task_num` int(11) DEFAULT NULL,
  `reward_level` varchar(500) DEFAULT NULL,
  `pay_count` varchar(500) DEFAULT NULL,
  `finish` tinyint(4) DEFAULT NULL,
  `enter` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `fifth_anniversary_give_flower_mail` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `fifth_anniversary_give_flower_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL,
  `log_type` int(11) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `user_server_id` bigint(20) DEFAULT NULL,
  `give_user_id` bigint(20) DEFAULT NULL,
  `give_user_server_id` bigint(20) DEFAULT NULL,
  `effect_id` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `score` int(11) DEFAULT NULL,
  `give_time` bigint(20) DEFAULT NULL,
  `flower_rank` int(11) DEFAULT NULL,
  `give_flower_rank` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fifth_anniversary_bp` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `unlock_payment` tinyint(4) DEFAULT NULL,
  `refund` tinyint(4) DEFAULT NULL,
  `bp_status` varchar(500) DEFAULT NULL,
  `payment_bp_state` varchar(500) DEFAULT NULL,
  `current_day` int(11) DEFAULT NULL,
  `cost_sign_day` int(11) DEFAULT 0,
  `last_login_time` bigInt(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_hero_lottery_activity`
(
    `id`               BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
    `user_id`          BIGINT(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
    `activity_id`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `enter_time`       BIGINT(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
    `coin_day`         INT(11)             DEFAULT '0',
    `daily_reset_time` BIGINT(20)          DEFAULT '0' COMMENT '每日重置时间',
    `count`            INT(11)             DEFAULT '0' COMMENT '已抽奖次数',
    `stage`            VARCHAR(200)        DEFAULT NULL COMMENT '已领取的进度奖励',
    `coin`             INT(11)             DEFAULT '0' COMMENT '抽奖道具数量',
    `free_coin`        INT(11)             DEFAULT '0' COMMENT '免费次数',
    `jump`             INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_aid` (`user_id`, `activity_id`) USING BTREE,
    KEY `idx_act_score` (`activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='副官转盘活动';

CREATE TABLE `mail_hero_lottery_activity`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL,
    `sender`      BIGINT(20) NOT NULL,
    `receiver`    BIGINT(20) NOT NULL,
    `mail_type`   INT(5)     NOT NULL,
    `send_time`   INT(10)    NOT NULL DEFAULT '0',
    `title`       BIGINT(20)          DEFAULT '0',
    `content`     BIGINT(20)          DEFAULT '0',
    `reward`      VARCHAR(2000)       DEFAULT NULL,
    `activity_id` BIGINT(20) NOT NULL DEFAULT '0',
    `coin`        INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `user_id` (`user_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `user_uranium_wish_card`
(
    `id`               BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
    `user_id`          BIGINT(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
    `activity_id`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `enter_time`       BIGINT(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
    `end_time`         BIGINT(20)          DEFAULT '0' COMMENT '活动结束时间',
    `is_paid`          TINYINT(4)          DEFAULT '0' COMMENT '购买许愿卡',
    `daily_count`      INT(11)             DEFAULT '0' COMMENT '每日许愿次数',
    `daily_count_used` INT(11)             DEFAULT '0' COMMENT '已使用的每日许愿次数',
    `daily_reset_time` BIGINT(20)          DEFAULT '0' COMMENT '每日重置时间',
    `extra_count`      INT(11)             DEFAULT '0' COMMENT '额外许愿次数',
    `extra_count_used` INT(11)             DEFAULT '0' COMMENT '已使用的额外许愿次数',
    `item_count`       INT(11)             DEFAULT '0' COMMENT '获得的铀矿总数量',
    `task_progress`    VARCHAR(200)        DEFAULT NULL COMMENT '任务进度',
    `tips`             VARCHAR(200)        DEFAULT NULL COMMENT '任务完成的提醒',
    `mail`             TINYINT(4)          DEFAULT '0' COMMENT '补发标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_aid` (`user_id`, `activity_id`) USING BTREE,
    KEY `idx_act_score` (`activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='铀矿许愿卡活动';

CREATE TABLE `mail_uranium_wish_card_reward`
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
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

ALTER TABLE `user_activity_pop_panel`
    ADD COLUMN `type` INT(11) NULL DEFAULT 0 COMMENT '弹板类型' AFTER `enter_time`;

CREATE TABLE `user_anni_cake_act_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `level` int(11) NOT NULL DEFAULT '0',
  `count` int(11) NOT NULL DEFAULT '0',
  `tasks` varchar(200) DEFAULT NULL,
  `status` varchar(200) DEFAULT NULL,
  `extra_reward` tinyint(4) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='周年蛋糕活动, 用户数据';

CREATE TABLE `user_fourth_anniversary` (
  `id`              BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`         BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `activity_id`     BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `enter_time`      BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `share_annals`    INT(11)                       DEFAULT '0' COMMENT '0:未分享,1:已领取分享奖励',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fourth_anniversary_annals` (
  `id`              BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`         BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `activity_id`     BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `repo_id`         INT(11)                       DEFAULT '0' COMMENT '报告条目的类型ID',
  `text_id_suffix`  VARCHAR(20)                   DEFAULT NULL COMMENT '文本ID的后缀',
  `v0`              VARCHAR(100)                   DEFAULT NULL,
  `v1`              VARCHAR(100)                   DEFAULT NULL,
  `v2`              VARCHAR(100)                   DEFAULT NULL,
  `v3`              VARCHAR(100)                   DEFAULT NULL,
  `v4`              VARCHAR(100)                   DEFAULT NULL,
  `v5`              VARCHAR(100)                  DEFAULT NULL,
  `ext`             VARCHAR(100)                  DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`user_id`,`activity_id`,`repo_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fourth_anniversary_bp` (
  `id`                  BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`             BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `activity_id`         BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `enter_time`          BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `score`               INT(11)                       DEFAULT '0'   COMMENT 'BP积分',
  `level`               INT(11)                       DEFAULT '0'   COMMENT 'BP等级',
  `unlock_senior`       INT(11)                       DEFAULT '0'   COMMENT '1:解锁高级奖励',
  `layers`              VARCHAR(500)                  DEFAULT NULL  COMMENT '已领奖的层级',
  `layers_senior`       VARCHAR(500)                  DEFAULT NULL  COMMENT '已领高级奖励的层级',
  `tips`                VARCHAR(100)                  DEFAULT '0'   COMMENT '红点提示',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fourth_anniversary_bp_task` (
  `id`                  BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`             BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `activity_id`         BIGINT(20) UNSIGNED NOT NULL  DEFAULT '0',
  `task_id`             INT(11)                       DEFAULT '0'   COMMENT '任务ID',
  `count`               INT(11)                       DEFAULT '0'   COMMENT '任务进度',
  `update_count_time`   INT(11)                       DEFAULT '0'   COMMENT '更新任务进度的时间',
  `finish_count`        INT(11)                       DEFAULT '0'   COMMENT '完成次数',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique` (`user_id`,`activity_id`,`task_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `user_monopoly_act_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `score` int(11) NOT NULL DEFAULT '0',
  `turn` int(11) NOT NULL DEFAULT '0',
  `node_id` int(11) NOT NULL DEFAULT '0',
  `hits` varchar(200) DEFAULT NULL,
  `tasks` varchar(200) DEFAULT NULL,
  `status` varchar(200) DEFAULT NULL,
  `buff` varchar(200) DEFAULT NULL,
  `stage_status` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE,
  KEY `act` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='大富翁活动, 用户数据';

CREATE TABLE `monopoly_act_info` (
  `act_id` bigint(20) NOT NULL DEFAULT '0',
  `settle_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='大富翁活动数据';

CREATE TABLE `mail_monopoly` (
  `id` bigint(20) unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `sender` bigint(20) NOT NULL DEFAULT '0' COMMENT '发送者',
  `receiver` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收者',
  `mail_type` int(11) NOT NULL DEFAULT '0' COMMENT '邮件类型',
  `send_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
  `title` bigint(20) unsigned NOT NULL COMMENT '邮件标题id',
  `content` bigint(20) unsigned NOT NULL COMMENT '邮件内容id',
  `reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
  `notice_type` int(5) DEFAULT '0',
  `title_text` varchar(100) DEFAULT NULL,
  `content_text` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
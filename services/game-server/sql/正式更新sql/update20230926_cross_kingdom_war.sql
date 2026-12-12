
ALTER TABLE `battle_chat_share`
ADD COLUMN `give_flower` varchar(500) NULL DEFAULT '' AFTER `data`;

CREATE TABLE `give_flower_cross_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `language` int(10) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `sys_icon` bigint(20) NOT NULL DEFAULT '0',
  `cus_icon` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `kingdom_member_gid` int(10) NOT NULL DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `group_id` int(10) DEFAULT '0',
  `flower_score` int(10) DEFAULT '0',
  `flower_refresh_time` bigint(20) NOT NULL DEFAULT '0',
  `give_flower_score` int(10) DEFAULT '0',
  `give_flower_refresh_time` bigint(20) NOT NULL DEFAULT '0',
  `alliance_name` varchar(1000) DEFAULT NULL,
  `alliance_short_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_activity` (`user_id`, `activity_id`) USING BTREE,
  KEY `activity_group` (`activity_id`, `group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `give_flower_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(10) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `group_id` int(10) NOT NULL DEFAULT '0',
  `rank_reward` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `server` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `give_flower_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `group_id` int(10) NOT NULL DEFAULT '0',
  `sender` bigint(20) NOT NULL DEFAULT '0',
  `receiver` bigint(20) NOT NULL DEFAULT '0',
  `send_time` bigint(20) NOT NULL DEFAULT '0',
  `effect_id` int(10) NOT NULL DEFAULT '0',
  `count` int(10) NOT NULL DEFAULT '0',
  `give_score` int(10) NOT NULL DEFAULT '0',
  `notice_type` int(10) NOT NULL,
  `processed` tinyint(4) NOT NULL,
  `is_new` tinyint(4) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `activity_processed` (`activity_id`,`processed`) USING BTREE,
  KEY `activity_receiver_noticetype` (`activity_id`,`receiver`, `notice_type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `annals_royal_war`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL DEFAULT 0,
    `activity_id` BIGINT(20) NOT NULL DEFAULT 0 COMMENT '最大积分对应的活动ID',
    `group_id`    INT(11)    NOT NULL DEFAULT 0 COMMENT '最大积分对应的服务器分组',
    `count`       INT(11)    NOT NULL DEFAULT 0 COMMENT '参与次数',
    `score`       BIGINT(20) NOT NULL DEFAULT 0 COMMENT '玩家最大积分',
    `rank`        INT(11)    NOT NULL DEFAULT 0 COMMENT '最大积分的排名',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = INNODB DEFAULT CHARSET = 'utf8' COMMENT ='年报-铁血战场';

CREATE TABLE `annals_three_kingdom_war`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL DEFAULT 0,
    `activity_id` BIGINT(20) NOT NULL DEFAULT 0 COMMENT '最大积分对应的活动ID',
    `group_id`    INT(11)    NOT NULL DEFAULT 0 COMMENT '最大积分对应的服务器分组',
    `count`       INT(11)    NULL     DEFAULT 0 COMMENT '参与次数',
    `score`       BIGINT(20) NOT NULL DEFAULT 0 COMMENT '最大积分',
    `rank`        INT(11)    NOT NULL DEFAULT 0 COMMENT '最大积分的排名',
    `alliance_id` BIGINT(20) NULL     DEFAULT 0 COMMENT '最大积分对应的联盟ID',
    `grade`       INT(11)    NULL     DEFAULT 0 COMMENT '联盟对应的排名',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = INNODB DEFAULT CHARSET = 'utf8' COMMENT ='年报-三角洲';

CREATE TABLE `annals_valley_war`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL DEFAULT 0,
    `activity_id` BIGINT(20) NOT NULL DEFAULT 0 COMMENT '最大积分对应的活动ID',
    `group_id`    INT(11)    NOT NULL DEFAULT 0 COMMENT '最大积分对应的服务器分组',
    `count`       INT(11)    NULL     DEFAULT 0 COMMENT '参与次数',
    `score`       BIGINT(20) NOT NULL DEFAULT 0 COMMENT '最大积分',
    `rank`        INT(11)    NOT NULL DEFAULT 0 COMMENT '最大积分的排名',
    `alliance_id` BIGINT(20) NULL     DEFAULT 0 COMMENT '最大积分的联盟ID',
    `grade`       INT(11)    NULL     DEFAULT 0 COMMENT '联盟对应的排名',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = INNODB DEFAULT CHARSET = 'utf8' COMMENT ='年报-主宰对决';

CREATE TABLE `uranium_wish_card_cross_info`
(
    `id`                  BIGINT(20) NOT NULL AUTO_INCREMENT,
    `activity_id`         BIGINT(20)   DEFAULT '0',
    `server_id`           INT(11)      DEFAULT '0',
    `user_id`             BIGINT(20)   DEFAULT '0',
    `score`               INT(11)      DEFAULT '0',
    `user_name`           VARCHAR(100) DEFAULT NULL,
    `alliance_short_name` VARCHAR(100) DEFAULT NULL,
    `update_time`         BIGINT(20)   DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `act` (`activity_id`),
    KEY `user_id` (`user_id`),
    KEY `server_id` (`server_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `activity_et_state`
(
    `activity_id`  bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `start_time`   bigint(20) NOT NULL DEFAULT '0' COMMENT '开始时间',
    `end_time`     bigint(20) NOT NULL DEFAULT '0' COMMENT '结束时间',
    `stage_map_id` varchar(200)        DEFAULT NULL,
    `mail_stage_reward` bigint(20)     DEFAULT '0' COMMENT '补发章节奖励的时间',
    PRIMARY KEY (`activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='ActivityType3048';

CREATE TABLE `user_et_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
  `curr_stage` int(11) DEFAULT '0' COMMENT '当前通关的最大章节',
  `stage_rewards` varchar(200) DEFAULT NULL,
  `item_effect` varchar(200) DEFAULT NULL COMMENT 'buff道具',
  `random_event_stage_mini` varchar(200) DEFAULT NULL COMMENT '随机事件已保底的章节',
  `stage_reward_time` bigint(20) DEFAULT '0' COMMENT '通关奖励补发标记',
  `action_power` int(11) DEFAULT '0',
  `start_recovery_time` int(11) DEFAULT '0',
  `preference` int(11) DEFAULT '-1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_aid` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1363 DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_task`
(
    `id`              BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '唯一ID',
    `user_id`         BIGINT(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
    `activity_id`     BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `enter_time`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '参与活动时间',
    `free_count_used` INT(11)             DEFAULT '0' COMMENT '已使用的免费次数',
    `buy_count_used`  INT(11)             DEFAULT '0' COMMENT '已使用的购买次数',
    `buy_count`       INT(11)             DEFAULT '0' COMMENT '已购买次数',
    `daily_refresh_time` BIGINT(11)       DEFAULT '0' COMMENT '每日刷新的时间',
    `refresh_count`   INT(11)             DEFAULT '0' COMMENT '已刷新次数',
    `refresh_time`    BIGINT(20)          DEFAULT '0' COMMENT '自动刷新时间',
    `ids`             VARCHAR(200)        DEFAULT NULL COMMENT '任务ID列表',
    `states`          VARCHAR(200)        DEFAULT NULL COMMENT '任务状态',
    `types`           VARCHAR(200)        DEFAULT NULL COMMENT '任务类型',
    `counts`          VARCHAR(200)        DEFAULT NULL COMMENT '任务进度值',
    `accept`          VARCHAR(200)        DEFAULT NULL COMMENT '任务接受时间',
    `history`         VARCHAR(1000)       DEFAULT NULL COMMENT '已经完成过的任务',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_aid` (`user_id`, `activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `user_et_army` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `soldier_map` varchar(1200) DEFAULT NULL,
  `wounded_map` varchar(1200) DEFAULT NULL,
  `start_cure_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_titan` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `titan_type` int(11) DEFAULT NULL,
  `config_gid` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`,`titan_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_warplane` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `config_gid` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_effect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `permanent` varchar(2000) DEFAULT NULL,
  `temporary` varchar(2000) DEFAULT NULL,
  `hero_skill` VARCHAR(2000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_map` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `map_status` varchar(100) DEFAULT NULL,
  `last_node_id` int(11) DEFAULT '-1',
  `last_map_id` int(11) DEFAULT '-1',
  `shops` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `mid` int(11) DEFAULT NULL,
  `stage_id` int(11) DEFAULT NULL,
  `node_id` int(11) DEFAULT NULL,
  `pass` tinyint(4) DEFAULT NULL,
  `bomb` tinyint(4) DEFAULT NULL,
  `type` int(11) DEFAULT NULL,
  `ori_soldier_map` varchar(2000) DEFAULT NULL,
  `effects` varchar(2000) DEFAULT NULL,
  `titan_config_gid` varchar(50) DEFAULT NULL,
  `warplane_config_gid` int(11) DEFAULT NULL,
  `shop` varchar(500) DEFAULT NULL,
  `sys_icon` bigint(20) DEFAULT NULL,
  `soldier_map` varchar(2000) DEFAULT NULL,
  `event_type` varchar(100) DEFAULT NULL,
  `reduce_item_count` int(11) DEFAULT '0',
  `star` int(11) DEFAULT '0',
  `use_item` varchar(200) DEFAULT NULL,
  `challenged` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_activity_stage` (`user_id`,`activity_id`,`stage_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_et_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `stage_id` int(11) DEFAULT NULL,
  `node_id` int(11) DEFAULT NULL,
  `star` int(11) DEFAULT NULL,
  `win` tinyint(4) DEFAULT '-1',
  `atk_kill` int(11) DEFAULT NULL,
  `atk_dead` int(11) DEFAULT NULL,
  `atk_wound` int(11) DEFAULT NULL,
  `def_survive` int(11) DEFAULT NULL,
  `def_kill` int(11) DEFAULT NULL,
  `def_dead` int(11) DEFAULT NULL,
  `def_wound` int(11) DEFAULT NULL,
  `atk_survive` int(11) DEFAULT NULL,
  `item_id` int(11) DEFAULT NULL,
  `timestamp` int(11) DEFAULT NULL,
  `playback_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `act_id` (`activity_id`),
  KEY `user_id_act_id_index` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_et_activity_log`
(
    `id`                 BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`            BIGINT(20) NOT NULL DEFAULT '0',
    `uid`                BIGINT(20) NOT NULL DEFAULT '0',
    `date_id`            INT(11)             DEFAULT '0',
    `last_time`          INT(11)             DEFAULT '0',
    `city_level`         INT(11)             DEFAULT '0',
    `activity_id`        BIGINT(20)          DEFAULT '0',
    `refresh_task_count` INT(11)             DEFAULT '0',
    `upgrade_warplane`   INT(11)             DEFAULT '0',
    `upgrade_titan`      INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE,
    KEY `uid` (`uid`) USING BTREE,
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `operate_et_map_log`
(
    `id`              BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`         BIGINT(20) NOT NULL DEFAULT '0',
    `uid`             BIGINT(20) NOT NULL DEFAULT '0',
    `date_id`         INT(11)             DEFAULT '0',
    `last_time`       INT(11)             DEFAULT '0',
    `city_level`      INT(11)             DEFAULT '0',
    `activity_id`     BIGINT(20)          DEFAULT '0',
    `map_id`          INT(11)             DEFAULT '0',
    `node_item_count` VARCHAR(2000)       DEFAULT NULL,
    `kill_count`      INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE,
    KEY `uid` (`uid`) USING BTREE,
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `operate_et_task_log`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL DEFAULT '0',
    `uid`         BIGINT(20) NOT NULL DEFAULT '0',
    `date_id`     INT(11)             DEFAULT '0',
    `last_time`   INT(11)             DEFAULT '0',
    `city_level`  INT(11)             DEFAULT '0',
    `activity_id` BIGINT(20)          DEFAULT '0',
    `type`        VARCHAR(200)        DEFAULT NULL,
    `task_id`     INT(11)             DEFAULT '0',
    `star`        INT(11)             DEFAULT '0',
    `accept`      INT(11)             DEFAULT '0',
    `complete`    INT(11)             DEFAULT '0',
    `expire`      INT(11)             DEFAULT '0',
    `giveup`      INT(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE,
    KEY `uid` (`uid`) USING BTREE,
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;


CREATE TABLE `mail_et_stage_reward`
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
    `stage_id`    VARCHAR(100)        DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    KEY `user_id` (`user_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `user_et_battle_report`
(
    `id`            BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`       BIGINT(20) DEFAULT NULL,
    `activity_id`   BIGINT(20) DEFAULT NULL,
    `stage_id`      INT(11)    DEFAULT NULL,
    `node_id`       INT(11)    DEFAULT NULL,
    `is_win`        TINYINT(4) DEFAULT NULL,
    `timestamp`     INT(11)    DEFAULT NULL,
    `soldier_power` BIGINT(20) DEFAULT NULL,
    `soldier_pop`   BIGINT(20) DEFAULT NULL,
    `wounded_pop`   BIGINT(20) DEFAULT NULL,
    `lose_power`    BIGINT(20) DEFAULT NULL,
    `kill_pop`      BIGINT(20) DEFAULT NULL,
    `playback_id`   BIGINT(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `user_activity` (`user_id`, `activity_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;


ALTER TABLE `user_info_ext`
ADD COLUMN `signature_change_time` bigint(20) DEFAULT '0' AFTER `client_memory`;


ALTER TABLE `user_novice_guidance_status_data`
    ADD COLUMN `activity_id` BIGINT(20) DEFAULT 0 NULL AFTER `act_type`;
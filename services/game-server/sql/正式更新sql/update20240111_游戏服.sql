CREATE TABLE `mail_survival_war`
(
    `id`        bigint(20)    NOT NULL,
    `user_id`   bigint(20)    NOT NULL,
    `sender`    bigint(20)             DEFAULT NULL,
    `receiver`  bigint(20)             DEFAULT NULL,
    `mail_type` int(11)                DEFAULT NULL,
    `send_time` int(11)                DEFAULT NULL,
    `title`     bigint(20)    NOT NULL DEFAULT '0',
    `content`   bigint(20)    NOT NULL DEFAULT '0',
    `reward`    varchar(1000)          DEFAULT NULL,
    `cate`      int(11)                DEFAULT '0',
    `v1`        varchar(2000) NOT NULL DEFAULT '',
    `v2`        varchar(2000) NOT NULL DEFAULT '',
    `v3`        varchar(2000) NOT NULL DEFAULT '',
    `v4`        varchar(2000) NOT NULL DEFAULT '',
    `v5`        varchar(2000) NOT NULL DEFAULT '',
    `v6`        varchar(2000) NOT NULL DEFAULT '',
    `v7`        varchar(2000) NOT NULL DEFAULT '',
    `v8`        varchar(2000) NOT NULL DEFAULT '',
    `v9`        varchar(2000) NOT NULL DEFAULT '',
    `v10`       varchar(2000) NOT NULL DEFAULT '',
    PRIMARY KEY (`id`),
    KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

CREATE TABLE `operate_survival_war_log`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT(20) NOT NULL DEFAULT '0',
    `uid`         BIGINT(20) NOT NULL DEFAULT '0',
    `date_id`     INT(11)    NOT NULL DEFAULT '0',
    `last_time`   INT(11)    NOT NULL DEFAULT '0',
    `city_level`  INT(11)    NOT NULL DEFAULT '0',
    `war_id`      BIGINT(20) NOT NULL DEFAULT '0',
    `activity_id` BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `round_id`    INT(11)    NOT NULL DEFAULT '0' COMMENT '轮次ID',
    `match_id`    INT(11)    NOT NULL DEFAULT '0' COMMENT '匹配时间',
    `type`        INT(11)    NOT NULL DEFAULT '0' COMMENT '日志类型',
    `gid`         INT(11)    NOT NULL DEFAULT '0' COMMENT '道具ID',
    `level`       INT(11)    NOT NULL DEFAULT '0' COMMENT '道具等级',
    `count`       INT(11)    NOT NULL DEFAULT '0' COMMENT '累计获得',
    `coin`        INT(11)    NOT NULL DEFAULT '0' COMMENT '活动代币',
    `mojo`        INT(11)    NOT NULL DEFAULT '0' COMMENT '金条',
    `aoz_coin`    INT(11)    NOT NULL DEFAULT '0' COMMENT 'AOZ代币',
    `free`        INT(11)    NOT NULL DEFAULT '0' COMMENT '免费购买次数',
    `cost`        INT(11)    NOT NULL DEFAULT '0' COMMENT '累计消耗',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE,
    KEY `uid` (`uid`) USING BTREE,
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE = INNODB DEFAULT CHARSET = utf8 COMMENT ='地格打点数据';

CREATE TABLE `survival_war_item`
(
    `id`      BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT(20) DEFAULT NULL,
    `gid`     INT(11)    DEFAULT NULL,
    `level`   INT(11)    DEFAULT NULL,
    `count`   INT(11)    DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `user` (`user_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `survival_war_item_buy`
(
    `id`       BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`  BIGINT(20)   DEFAULT NULL,
    `war_id`   BIGINT(20)   DEFAULT NULL,
    `activity_id` BIGINT(20) NOT NULL,
    `round_id`    INT(11)    NOT NULL,
    `item_buy` VARCHAR(200) DEFAULT NULL,
    `item_use` VARCHAR(200) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`),
    KEY `war_id` (`war_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

CREATE TABLE `survival_war_user_inspire`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT,
    `activity_id` bigint(20) NOT NULL DEFAULT '0',
    `round_id`    int(11)    NOT NULL DEFAULT '0',
    `war_id`      bigint(20) NOT NULL DEFAULT '0',
    `alliance_id` bigint(20) NOT NULL DEFAULT '0',
    `user_id`     bigint(20) NOT NULL DEFAULT '0',
    `count`       int(11)    NOT NULL DEFAULT '0' COMMENT '鼓舞次数',
    `cost`        int(11)    NOT NULL DEFAULT '0' COMMENT '累计消耗代币',
    PRIMARY KEY (`id`),
    KEY `idx_aid` (`activity_id`, `round_id`, `alliance_id`, `user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT ='地格玩家鼓舞记录';

CREATE TABLE `survival_war_user_score`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT,
    `user_id`     bigint(20) NOT NULL,
    `activity_id` bigint(20)          DEFAULT '0',
    `season_id`   int(11)             DEFAULT '0' COMMENT '赛季',
    `round_id`    int(11)             DEFAULT '0' COMMENT '轮次',
    `war_id`      int(11)    NOT NULL DEFAULT '0',
    `coin`        int(11)    NOT NULL DEFAULT '0' COMMENT '支付累计积分',
    `stage`       varchar(100)        DEFAULT NULL COMMENT '奖励状态',
    `mail`        int(11)             DEFAULT '0' COMMENT '补发标记',
    `choose_time` int(11)             DEFAULT '0' COMMENT '调时标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_user_act` (`user_id`, `activity_id`, `round_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

CREATE TABLE `topic_survival_share`
(
    `id`    bigint(20) NOT NULL AUTO_INCREMENT,
    `sur_w` bigint(20)   DEFAULT NULL,
    `sur_a` varchar(100) DEFAULT NULL,
    `sur_s` bigint(20)   DEFAULT NULL,
    `sur_l` bigint(20)   DEFAULT NULL,
    `sur_r` int(11)      DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

alter table topic_info
    add sur_share_id bigint default -1 null;

alter table alliance_chat
    add sur_share_id bigint default -1 null;

ALTER TABLE `user_info_ext`
    ADD COLUMN `survival_war_id`       BIGINT(20) NULL DEFAULT '0',
    ADD COLUMN `survival_alli_node_id` BIGINT(20) NULL DEFAULT '0';

ALTER TABLE `mail_pvp`
    ADD COLUMN `survival_war_id` BIGINT(20) NULL DEFAULT '0',
    ADD COLUMN `node_id`         BIGINT(20) NULL DEFAULT '0';
	
ALTER TABLE `alliance_chat` 
ADD COLUMN `v4` VARCHAR(100) NULL DEFAULT '' AFTER `v3`,
ADD COLUMN `v5` VARCHAR(100) NULL DEFAULT '' AFTER `v4`;

ALTER TABLE `user_uranium_wish_card`
    ADD COLUMN `paid_time`   BIGINT(20)                           NULL DEFAULT 0 COMMENT '购买时间' AFTER `end_time`,
    ADD COLUMN `daily_times` VARCHAR(200) COLLATE utf8_general_ci NULL COMMENT '每日次数' AFTER `item_count`,
    ADD COLUMN `mail_count`  INT(11)                              NULL DEFAULT 0 COMMENT '补发的数量' AFTER `mail`;
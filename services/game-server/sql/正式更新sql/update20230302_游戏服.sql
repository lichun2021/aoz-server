ALTER TABLE `mail_alliance_popularity`
    ADD COLUMN `season_id` INT(11) DEFAULT 0 NULL COMMENT '赛季id' AFTER `month`;

CREATE TABLE `user_popularity_new`
(
    `id`      BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT(20) UNSIGNED NOT NULL,
    `year_id` INT(11) UNSIGNED    NOT NULL DEFAULT '0',
    `cd`      BIGINT(20) UNSIGNED          DEFAULT '0',
    `mth1`    INT(11) UNSIGNED             DEFAULT '0',
    `mth2`    INT(11) UNSIGNED             DEFAULT '0',
    `mth3`    INT(11) UNSIGNED             DEFAULT '0',
    `mth4`    INT(11) UNSIGNED             DEFAULT '0',
    `mth5`    INT(11) UNSIGNED             DEFAULT '0',
    `mth6`    INT(11) UNSIGNED             DEFAULT '0',
    `mth7`    INT(11) UNSIGNED             DEFAULT '0',
    `mth8`    INT(11) UNSIGNED             DEFAULT '0',
    `mth9`    INT(11) UNSIGNED             DEFAULT '0',
    `mth10`   INT(11) UNSIGNED             DEFAULT '0',
    `mth11`   INT(11) UNSIGNED             DEFAULT '0',
    `mth12`   INT(11) UNSIGNED             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_year_id` (`year_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

INSERT INTO user_popularity_new (user_id, year_id, mth1)
SELECT user_id, '2023', max_popularity
FROM user_popularity
WHERE last_year_clear_time >= REPLACE(UNIX_TIMESTAMP('2023-1-1 00:00:00.000'), '.', '');

CREATE TABLE `alliance_popularity`
(
    `id`          BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `alliance_id` BIGINT(20) UNSIGNED NOT NULL DEFAULT '0' COMMENT '联盟id',
    `year_id`     INT(11) UNSIGNED    NOT NULL DEFAULT '0' COMMENT '当前年份',
    `mth1`        INT(11) UNSIGNED             DEFAULT '0',
    `mth2`        INT(11) UNSIGNED             DEFAULT '0',
    `mth3`        INT(11) UNSIGNED             DEFAULT '0',
    `mth4`        INT(11) UNSIGNED             DEFAULT '0',
    `mth5`        INT(11) UNSIGNED             DEFAULT '0',
    `mth6`        INT(11) UNSIGNED             DEFAULT '0',
    `mth7`        INT(11) UNSIGNED             DEFAULT '0',
    `mth8`        INT(11) UNSIGNED             DEFAULT '0',
    `mth9`        INT(11) UNSIGNED             DEFAULT '0',
    `mth10`       INT(11) UNSIGNED             DEFAULT '0',
    `mth11`       INT(11) UNSIGNED             DEFAULT '0',
    `mth12`       INT(11) UNSIGNED             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_alli_id` (`alliance_id`),
    KEY `idx_year_id` (`year_id`)
) ENGINE = INNODB DEFAULT CHARSET = utf8;

INSERT INTO alliance_popularity (alliance_id, year_id, mth1)
SELECT id, '2023', year_popularity
FROM alliance
WHERE last_popularity_month_reward_time >= REPLACE(UNIX_TIMESTAMP('2023-1-1 00:00:00.000'), '.', '');

CREATE TABLE `user_popularity_reward`
(
    `id`        BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id`   BIGINT(20) UNSIGNED NOT NULL,
    `year_id`   INT(11) UNSIGNED             DEFAULT '0',
    `season_id` INT(11) UNSIGNED    NOT NULL DEFAULT '0',
    `stage`     VARCHAR(200)                 DEFAULT NULL COMMENT '已发放的阶段奖励',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_season_id` (`year_id`, `season_id`)
) ENGINE = INNODB
  DEFAULT CHARSET = utf8;

CREATE TABLE `alliance_popularity_reward`
(
    `id`          BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
    `alliance_id` BIGINT(20) UNSIGNED NOT NULL,
    `year_id`     INT(11) UNSIGNED             DEFAULT '0',
    `season_id`   INT(11) UNSIGNED    NOT NULL DEFAULT '0',
    `stage`       VARCHAR(200)                 DEFAULT NULL COMMENT '已发放的阶段奖励',
    PRIMARY KEY (`id`),
    KEY `idx_alli_id` (`alliance_id`),
    KEY `idx_season_id` (`year_id`, `season_id`)
) ENGINE = INNODB
  DEFAULT CHARSET = utf8;


CREATE TABLE `alliance_ext`
(
    `id`                     BIGINT(20) NOT NULL,
    `send_popu_first_reward` TINYINT(4) DEFAULT '0' COMMENT '1:赛季声望上线补发奖励',
    PRIMARY KEY (`id`)
) ENGINE = INNODB
  DEFAULT CHARSET = utf8;

ALTER TABLE `alliance_popularity_history_reward_log`
    ADD COLUMN `season_id`         INT(11) NULL COMMENT '赛季ID' AFTER `month_popularity`,
    ADD COLUMN `season_popularity` INT(11) NULL COMMENT '赛季声望' AFTER `season_id`,
    ADD COLUMN `stage`             INT(11) NULL COMMENT '发奖阶段' AFTER `season_popularity`,
    ADD COLUMN `buff_gid`          INT(11) NULL COMMENT '联盟buff' AFTER `stage`;


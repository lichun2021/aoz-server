ALTER TABLE `user_incity_war_activity`
    ADD COLUMN `level_reward`      VARCHAR(100)         NULL COMMENT '已领取的巨炮等级奖励' AFTER `cur_stage`,
    ADD COLUMN `level_reward_time` BIGINT(20) DEFAULT 0 NULL COMMENT '巨炮等级奖励领取完毕的时间' AFTER `level_reward`;
ALTER TABLE `activity_incity_war_state`
    ADD COLUMN `level_reward_time` BIGINT(20) DEFAULT 0 NULL COMMENT '补发巨炮等级奖励' AFTER `final_rank_time`,
    ADD COLUMN `top10_mail_time`   BIGINT(20) DEFAULT 0 NULL COMMENT 'top10邮件' AFTER `level_reward_time`;

CREATE TABLE `mail_incity_war_activity_level_reward`
(
    `id`          bigint(20) NOT NULL,
    `user_id`     bigint(20) NOT NULL,
    `sender`      bigint(20) NOT NULL,
    `receiver`    bigint(20) NOT NULL,
    `mail_type`   int(5)     NOT NULL,
    `title`       bigint(20) NOT NULL DEFAULT '0',
    `content`     bigint(20) NOT NULL DEFAULT '0',
    `reward`      varchar(1000)       DEFAULT NULL,
    `send_time`   bigint(20)          DEFAULT NULL,
    `activity_id` bigint(20)          DEFAULT '0' COMMENT '活动id',
    PRIMARY KEY (`id`),
    KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

CREATE TABLE `user_community_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `last_pop_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `legend_war_item_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `item_buy` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
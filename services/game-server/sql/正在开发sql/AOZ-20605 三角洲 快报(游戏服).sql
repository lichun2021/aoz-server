CREATE TABLE `three_kingdom_war_user`
(
    `id`                   bigint(20) NOT NULL AUTO_INCREMENT,
    `activity_id`          bigint(20) NOT NULL DEFAULT '0',
    `war_id`               bigint(20) NOT NULL DEFAULT '0',
    `user_id`              bigint(20) NOT NULL DEFAULT '0',
    `continuous_kill_tip`  bigint(20)          DEFAULT '0' COMMENT '连续杀敌红点提示',
    `island_destroyed_tip` varchar(200)        DEFAULT NULL COMMENT '战场快报红点提示',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;
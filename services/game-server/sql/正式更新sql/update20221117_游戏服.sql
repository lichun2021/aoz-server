alter table build_act_user_shop
    add stage_status varchar(200) null;

CREATE TABLE `user_webpay_bonus_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `enter_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '参加活动的时间戳，单位毫秒',
  `paid` varchar(500) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
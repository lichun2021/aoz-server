CREATE TABLE `person_bundle_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `country_code` varchar(100) DEFAULT NULL COMMENT '玩家在取bundle时候使用指定country_code而不是通过IP判断',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `payment_exception_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `order_user` varchar(100) DEFAULT NULL,
  `source_order_id` varchar(1000) DEFAULT NULL,
  `timestamp` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `source_order_id` (`source_order_id`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

alter table space_war_hospital
    add war_id bigint default 0;

CREATE TABLE `user_titan_ad` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `state` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

alter table build_act_user_shop
    add floor int null;
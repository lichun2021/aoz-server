CREATE TABLE `startup_shield_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create_time` bigint(20) DEFAULT '0',
  `duration` bigint(20) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `valid` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `vn_payment_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `time` bigint(20) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `order_id` varchar(45) DEFAULT NULL,
  `amount` float DEFAULT NULL,
  `currency` varchar(45) DEFAULT NULL,
  `payment_type` varchar(200) DEFAULT NULL,
  `merchant` varchar(200) DEFAULT NULL,
  `request_time` bigint(20) DEFAULT NULL,
  `trace_id` varchar(200) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `sign` varchar(500) DEFAULT NULL,
  `vn_amount` float DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `gid` (`gid`),
  KEY `uid` (`user_id`),
  KEY `oid` (`order_id`),
  KEY `t` (`time`),
  KEY `rt` (`request_time`),
  KEY `st` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

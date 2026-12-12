CREATE TABLE `appstore_receipt` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `amount` float DEFAULT '0',
  `source_order_id` varchar(200) DEFAULT NULL,
  `product_id` varchar(45) DEFAULT NULL,
  `receipt` text,
  `time` bigint(20) DEFAULT NULL,
  `root_source_order` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `soid` (`source_order_id`),
  KEY `uid` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
CREATE TABLE `onestore_purchase_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `purchase_id` varchar(100) DEFAULT NULL,
  `game_order_id` varchar(100) DEFAULT NULL,
  `product_id` varchar(100) DEFAULT NULL,
  `purchase_details` varchar(2000) DEFAULT NULL,
  `timestamp` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `game_order_id_UNIQUE` (`game_order_id`),
  KEY `purchase_id` (`purchase_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `onestore_voided_purchase` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `purchase_id` varchar(500) NOT NULL,
  `voided_time` bigint(20) DEFAULT '0',
  `purchase_time` bigint(20) DEFAULT '0',
  `package_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `purchase_id` (`purchase_id`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


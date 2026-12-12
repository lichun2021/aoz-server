CREATE TABLE `appstore_timeout_receipt` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `source` varchar(200) DEFAULT NULL,
  `source_order_id` varchar(200) DEFAULT NULL,
  `product_id` varchar(200) DEFAULT NULL,
  `purchase_time` bigint(20) DEFAULT NULL,
  `date_id` int(10) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `sourceOrderID` (`source_order_id`) USING BTREE,
  KEY `userId` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
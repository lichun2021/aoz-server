CREATE TABLE `google_refund_error` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `source_order_id` varchar(100) DEFAULT NULL COMMENT '原始订单号',
  `purchase_token` varchar(1000) DEFAULT NULL COMMENT '订单token',
  `voided_time` bigint(20) DEFAULT '0' COMMENT '用户退款时间',
  `refund_time` bigint(20) DEFAULT '0' COMMENT '当前时间戳',
  PRIMARY KEY (`id`),
  KEY `void_time` (`voided_time`),
  KEY `refund_time` (`refund_time`),
  KEY `source_order_id` (`source_order_id`),
  KEY `purchase_token` (`purchase_token`(255))
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;
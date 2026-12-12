CREATE TABLE `google_purchase_info_source` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `source_order_id` varchar(255) NOT NULL COMMENT '订单的google id',
  `purchase_token` varchar(1000) DEFAULT NULL COMMENT 'google传回来的购买数据',
  PRIMARY KEY (`id`),
  UNIQUE KEY `source_order_id` (`source_order_id`),
  KEY `purchase_token` (`purchase_token`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='记录purchase_token和source_order_id，方便退款系统找到对应订单信息';

#数据库已更新
CREATE TABLE `channel_order_check_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` varchar(100) DEFAULT NULL COMMENT '控制分类类型，可自定义字符串，不同作用不同名字',
  `payment_channel` varchar(100) DEFAULT NULL COMMENT '支付渠道camel_google',
  `start_id` bigint(20) DEFAULT '0' COMMENT '执行检查最大的id',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4;
ALTER TABLE `google_purchase_info_source` 
ADD COLUMN `product_id` VARCHAR(100) NULL AFTER `purchase_token`, ALGORITHM=INPLACE, LOCK=NONE;

INSERT INTO `channel_order_check_config` (`id`, `type`, `payment_channel`, `start_id`) VALUES ('1', 'check_google_sandbox', 'camel_google', '1');

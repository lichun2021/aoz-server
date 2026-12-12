CREATE TABLE `refund_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `payment_channel` varchar(100) DEFAULT NULL COMMENT '支付渠道camel_google,paypal,camel_amazon,camel_ios,camel_zh_ios 当中1种',
  `refund_start_time` bigint(20) DEFAULT '0' COMMENT '执行退款的起始时间 单位毫秒',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `refund_monitor` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `time` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `total_amount` double NOT NULL,
  `total_count` int(11) NOT NULL,
  `device_id` varchar(100) NOT NULL,
  `pass` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `refund_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `source_order_id` varchar(1000) NOT NULL,
  `status` int(11) NOT NULL DEFAULT '0' COMMENT '0请求失败和214错误（会重发），1是请求成功，2请求报错，',
  `total_mojo_value` int(11) DEFAULT '0',
  `time` bigint(20) DEFAULT '0',
  `data_input` varchar(8000) DEFAULT NULL,
  `record_refund_time` int(11) NOT NULL DEFAULT '0',
  `refund_source` int(11) DEFAULT '0',
  `source` varchar(45) DEFAULT 'camel_google',
  `user_id` bigint(20) DEFAULT NULL COMMENT '任务id',
  `task_id` int(11) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `game_order_id` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `source_order_id` (`source_order_id`(255)),
  KEY `source` (`source`),
  KEY `uid` (`user_id`),
  KEY `tid` (`task_id`),
  KEY `sid` (`server_id`),
  KEY `gid` (`game_order_id`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8;

CREATE TABLE `appstore_callback` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `time` bigint(20) NOT NULL,
  `environment` varchar(100) DEFAULT NULL,
  `notification_type` varchar(100) DEFAULT NULL,
  `original_transaction_id` varchar(200) DEFAULT NULL,
  `auto_renew_status` tinyint(1) DEFAULT NULL,
  `expiration_intent` varchar(200) DEFAULT NULL,
  `receipt_data` longtext,
  `auto_renew_product_id` varchar(100) DEFAULT NULL,
  `is_update_order` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `time` (`time`),
  KEY `otid` (`original_transaction_id`),
  KEY `pid` (`auto_renew_product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

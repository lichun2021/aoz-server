CREATE TABLE `google_purchase_info` (
  `game_order_id` varchar(200) NOT NULL,
  `purchase_token` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`game_order_id`),
  KEY `purchase_token` (`purchase_token`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `google_voided_purchase` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `purchase_token` varchar(1000) NOT NULL,
  `voided_time` bigint(20) DEFAULT '0',
  `package_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `void_time` (`voided_time`),
  KEY `purchase_token` (`purchase_token`(255)),
  KEY `package__time` (`package_name`(255),`voided_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `record_device` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `idfa` varchar(100) DEFAULT NULL,
  `device_id` varchar(100) DEFAULT NULL,
  `game_order_id` varchar(45) DEFAULT NULL,
  `ip` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `goi` (`game_order_id`),
  KEY `idfa` (`idfa`),
  KEY `di` (`device_id`),
  KEY `ip` (`ip`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `refund_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `source_order_id` varchar(1000) NOT NULL,
  `status` int(11) NOT NULL DEFAULT '0',
  `total_mojo_value` int(11) DEFAULT '0',
  `time` bigint(20) DEFAULT '0',
  `data_input` varchar(8000) DEFAULT NULL,
  `record_refund_time` int(11) NOT NULL DEFAULT '0',
  `refund_source` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `source_order_id` (`source_order_id`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `subscription` (
  `user_id` bigint(20) NOT NULL,
  `source_order_id` varchar(100) DEFAULT NULL,
  `game_order_id` varchar(100) DEFAULT NULL,
  `current_order_id` varchar(100) DEFAULT NULL,
  `product_id` varchar(100) DEFAULT NULL,
  `price_currency_code` varchar(45) DEFAULT NULL,
  `price_amount_micros` bigint(20) DEFAULT NULL,
  `buy_channel` varchar(45) DEFAULT NULL,
  `purchase_token` varchar(300) DEFAULT NULL,
  `auto_renewing` tinyint(1) DEFAULT NULL,
  `purchase_type` int(11) DEFAULT NULL,
  `payment_state` int(11) DEFAULT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `expiry_time` bigint(20) DEFAULT NULL,
  `active` tinyint(1) DEFAULT NULL,
  `cancel_reason` varchar(500) DEFAULT NULL,
  `cancel_result` varchar(500) DEFAULT NULL,
  `check_status` int(11) DEFAULT NULL,
  `amount` float DEFAULT '0',
  `main_order_state` int(11) DEFAULT '0',
  `sync_time` bigint(20) DEFAULT '0',
  `linked_purchase_token` varchar(300) DEFAULT NULL,
  `new_order` varchar(100) DEFAULT NULL,
  `cancel_sync` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `soid` (`source_order_id`),
  KEY `goid` (`game_order_id`),
  KEY `tk` (`purchase_token`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `success_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(11) DEFAULT NULL,
  `payment_channel` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `source_order_id` varchar(1000) CHARACTER SET latin1 DEFAULT NULL,
  `game_order_id` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `amount` float DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `mojo` int(11) DEFAULT NULL,
  `free_mojo` int(11) DEFAULT NULL,
  `total_mojo` int(11) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `user_name` varchar(45) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `city_level` int(11) DEFAULT NULL,
  `country_code` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `user_channel` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `rewards` varchar(500) CHARACTER SET latin1 DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `source` varchar(45) CHARACTER SET latin1 DEFAULT NULL,
  `total_free_mojo` int(11) DEFAULT NULL,
  `refund` int(11) DEFAULT '0',
  `redeem` tinyint(1) DEFAULT '0',
  `item_mojo` int(11) DEFAULT '0',
  `refund_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `source_order_id` (`source_order_id`(767)),
  KEY `game_order_id` (`game_order_id`),
  KEY `c_t` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

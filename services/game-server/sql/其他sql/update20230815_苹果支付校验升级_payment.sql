CREATE TABLE `ios_verify_config` (
  `id` int(11) NOT NULL,
  `ios_type` int(11) DEFAULT NULL,
  `kid` varchar(100) DEFAULT NULL,
  `bundle_id` varchar(100) DEFAULT NULL,
  `issuer_id` varchar(100) DEFAULT NULL,
  `key_file` varchar(500) DEFAULT NULL,
  `desc` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `appstore_receipt_server_api_error` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `response_code` int(10) DEFAULT NULL,
  `transaction_id` varchar(100) DEFAULT NULL,
  `ios_type` int(10) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
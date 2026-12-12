CREATE TABLE `code_device` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `gift_code` varchar(100) DEFAULT NULL,
  `device_id` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `gift_code` (`gift_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='礼包码检查是否同设备领取';
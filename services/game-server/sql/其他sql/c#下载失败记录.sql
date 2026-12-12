CREATE TABLE `c_bundle_error` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `timestamp` int(11) DEFAULT NULL,
  `date_id` varchar(10) DEFAULT NULL,
  `ip` varchar(50) DEFAULT NULL,
  `channel` varchar(50) DEFAULT NULL,
  `device_id` varchar(100) DEFAULT NULL,
  `device_model` varchar(100) DEFAULT NULL,
  `client_version` varchar(80) DEFAULT NULL,
  `error_text` text,
  PRIMARY KEY (`id`),
  KEY `channel` (`channel`),
  KEY `client_version` (`client_version`),
  KEY `date_id` (`date_id`),
  KEY `device_id` (`device_id`),
  KEY `timestamp` (`timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
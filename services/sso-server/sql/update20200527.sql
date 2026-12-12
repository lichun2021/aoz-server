CREATE TABLE `taiqi_zone_config` (
  `auto_id` int(11) NOT NULL AUTO_INCREMENT,
  `id` int(11) NOT NULL,
  `name` varchar(100) DEFAULT NULL,
  `channel_set` varchar(1000) DEFAULT NULL,
  `base_version` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`auto_id`),
  KEY `id` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

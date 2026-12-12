CREATE TABLE `c_bundle_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `info` varchar(1000) DEFAULT NULL,
  `channel_set` varchar(500) DEFAULT NULL,
  `bundle_url` varchar(200) DEFAULT NULL,
  `prior_country_code` varchar(45) DEFAULT NULL COMMENT '匹配结果排序中放前面的国家/地区',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
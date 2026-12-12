CREATE TABLE `taiqi_bundle_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `base_version` varchar(100) DEFAULT NULL,
  `bundle_url` varchar(100) DEFAULT NULL,
  `bundle_version` int(11) DEFAULT '0',
  `channel_set` varchar(1000) DEFAULT NULL,
  `server_ids` varchar(1000) DEFAULT NULL,
  `country_code` varchar(45) DEFAULT NULL,
  `bundle_group` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `taiqi_bundle_config` 
ADD COLUMN `info` varchar(1000) DEFAULT NULL AFTER `base_version`;

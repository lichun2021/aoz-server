CREATE TABLE `server_shield` (
  `server_id` int(10) unsigned NOT NULL,
  `shield_version` bigint(10) unsigned NOT NULL,
  `shield_time` bigint(20) unsigned NOT NULL,
  `shield_channel` varchar(1000) DEFAULT '',
  `shield_all` int(10) DEFAULT '0',
  `shield_country` varchar(1000) NOT NULL DEFAULT '',
  `shield_bind_channel` varchar(1000) DEFAULT '',
  `shield_client_version` varchar(1000) DEFAULT '',
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `server_valve` (
  `server_id` int(11) NOT NULL,
  `anti_indulged_channels` varchar(1000) DEFAULT '',
  `virtual_phone` varchar(45) DEFAULT '',
  `wash_data_sql` varchar(1000) DEFAULT '',
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8

INSERT INTO `server_valve` (server_id,`anti_indulged_channels`,`virtual_phone`,`wash_data_sql`) VALUES (1, 'camel_google_dev,camel_banshu', '', '');

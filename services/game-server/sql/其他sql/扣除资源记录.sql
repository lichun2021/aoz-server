CREATE TABLE `user_resource_deduct_records` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `timestamp` int(11) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `flame` int(11) DEFAULT '0',
  `mojo` int(11) DEFAULT '0',
  `food` int(11) DEFAULT '0',
  `food2` int(11) DEFAULT '0',
  `oil` int(11) DEFAULT '0',
  `oil2` int(11) DEFAULT '0',
  `iron` int(11) DEFAULT '0',
  `iron2` int(11) DEFAULT '0',
  `rareEarth` int(11) DEFAULT '0',
  `rareEarth2` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `timestamp` (`timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
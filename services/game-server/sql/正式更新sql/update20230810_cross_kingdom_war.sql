CREATE TABLE `royal_war_join_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `field1` int(11) DEFAULT '0',
  `field2` int(11) DEFAULT '0',
  `field3` int(11) DEFAULT '0',
  `field4` int(11) DEFAULT '0',
  `field5` int(11) DEFAULT '0',
  `field6` int(11) DEFAULT '0',
  `field7` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `war_status` (`war_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
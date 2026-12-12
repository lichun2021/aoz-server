CREATE TABLE `activity_type_weight` (
  `type_id` int(11) NOT NULL,
  `name` varchar(500) DEFAULT NULL,
  `weight` int(11) DEFAULT NULL,
  PRIMARY KEY (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

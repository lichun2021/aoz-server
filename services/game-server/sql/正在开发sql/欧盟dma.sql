CREATE TABLE `device_dma` (
  `device_id` varchar(100) NOT NULL,
  `is_agree` int(11) DEFAULT '-1',
  PRIMARY KEY (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
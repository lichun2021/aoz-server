CREATE TABLE `pc_bundle_url` (
  `id` bigint(20) NOT NULL,
  `url` varchar(100) DEFAULT NULL,
  `region` varchar(45) DEFAULT NULL,
  `size` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
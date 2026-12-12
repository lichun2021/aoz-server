CREATE TABLE `user_icon_file` (
  `id` bigint(20) NOT NULL,
  `file_upload` longblob,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_icon_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `status` int(5) NOT NULL,
  `upload_time` int(10) NOT NULL,
  `flag` tinyint(1) DEFAULT '0',
  `fbshare` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=11644 DEFAULT CHARSET=utf8;
CREATE TABLE `cross_mine_server_user_count` (
  `server_id` bigint(20) NOT NULL,
  `count` int(11) DEFAULT NULL,
  `update_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

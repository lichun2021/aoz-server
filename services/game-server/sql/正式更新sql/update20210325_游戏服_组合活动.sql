CREATE TABLE `decorate_chris_tree_user_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT 0,
  `act_id` bigint(20) DEFAULT 0,
  `score` int(11) DEFAULT 0,
  `server_id` int(11) DEFAULT 0,
  `group_id` int(11) DEFAULT 0,
  `alliance_name` varchar(200) DEFAULT '',
  `alliance_short_name` varchar(200) DEFAULT '',
  
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
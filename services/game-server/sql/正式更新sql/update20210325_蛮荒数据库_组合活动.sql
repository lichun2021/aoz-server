CREATE TABLE `decorate_chris_tree_user_cross` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT 0,
  `act_id` bigint(20) DEFAULT 0,
  `score` int(11) DEFAULT 0,
  `server_id` int(11) DEFAULT 0,
  `group_id` int(11) DEFAULT 0,
  `alliance_name` varchar(200) DEFAULT '',
  `alliance_short_name` varchar(200) DEFAULT '',
  `user_name` varchar(200) DEFAULT '',
  `icon` int(11) DEFAULT 0,
  `custom_icon` int(11) DEFAULT 0,
  `icon_box` int(11) DEFAULT 0,
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `group_id` (`group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
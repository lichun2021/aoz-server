CREATE TABLE `operate_repeat_chat_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `md5` varchar(40) DEFAULT '',
  `def_text` longtext,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(10) NOT NULL DEFAULT '0',
  `create_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `md5` (`md5`)
) ENGINE=InnoDB AUTO_INCREMENT=217 DEFAULT CHARSET=utf8;
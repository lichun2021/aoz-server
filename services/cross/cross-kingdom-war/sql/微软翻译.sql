CREATE TABLE `camel_cloud_translate_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `md5` varchar(40) DEFAULT '',
  `def_lan` int(10) DEFAULT '0',
  `def_text` longtext,
  `tran_lan` int(10) DEFAULT '0',
  `tran_text` longtext,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `date_id` int(10) NOT NULL DEFAULT '0',
  `chat_type` bigint(20) NOT NULL DEFAULT '0',
  `chat_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` int(10) DEFAULT '0',
  `api_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `chat_type` (`chat_type`) USING BTREE,
  KEY `chat_id` (`chat_id`) USING BTREE,
  KEY `def_lan` (`def_lan`) USING BTREE,
  KEY `tran_lan` (`tran_lan`) USING BTREE,
  KEY `api_type` (`api_type`) USING BTREE,
  KEY `md5` (`md5`)
) ENGINE=InnoDB AUTO_INCREMENT=12862 DEFAULT CHARSET=utf8;

CREATE TABLE `camel_cloud_translate_api` (
  `server_id` int(10) unsigned NOT NULL,
  `new_api_type` int(10) unsigned NOT NULL,
  `new_api_count` int(10) unsigned NOT NULL,
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

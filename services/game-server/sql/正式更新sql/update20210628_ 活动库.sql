CREATE TABLE `server_function_forbidden` (
  `server_id` int(10) NOT NULL DEFAULT '0',
  `approve_icon` int(10) DEFAULT '0',
  `channel_list` varchar(1000) DEFAULT '' COMMENT ' 玩家channel列表,用, 分开',
  `country_list` varchar(1000) DEFAULT '' COMMENT '通过IP获取的 玩家country列表,用, 分开',
  `language_list` varchar(1000) DEFAULT '' COMMENT ' 玩家语言列表,用, 分开',
  `function_list` varchar(2000) DEFAULT NULL COMMENT '需要屏蔽的功能列表,用, 分开',
  `forbidden_cn_server` int(11) DEFAULT NULL COMMENT '1表示CN服生效',
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
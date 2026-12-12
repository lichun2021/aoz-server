CREATE TABLE `server_bind_email` (
  `server_id` int(10) unsigned NOT NULL comment '服务器id, -1表示通用',
  `bind_email` varchar(100) DEFAULT NULL comment '绑定邮箱的中心服务器地址',
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='邮箱绑定的地址配置';
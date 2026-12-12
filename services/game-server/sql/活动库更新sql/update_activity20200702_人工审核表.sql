CREATE TABLE `manual_audit` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL comment '发送者的user_id',
  `audit_type` int(5) NOT NULL comment '类型,个人签名=1,联盟介绍=2,联盟日程=3',
  `send_time` int(10) DEFAULT '0' comment '本表中缓存的邮件尚未发送,此字段并未赋值',
  `content_str` varchar(10000) DEFAULT NULL comment 'base64后的聊天内容',
  `processed` boolean DEFAULT FALSE comment '本条目是否已被人工审核过',

  `language` int(10) DEFAULT '0' comment '联盟介绍的request_language',
  `announcement` varchar(10000) DEFAULT NULL comment '联盟介绍的request_announcement',
  `name` varchar(1000) DEFAULT NULL comment '联盟介绍的request_name',
  `short_name` varchar(45) DEFAULT NULL comment '联盟介绍的request_short_name',
  `need_verify` boolean DEFAULT false comment '联盟介绍的request_need_verify',
  `min_power` bigint(20) DEFAULT '0' comment '联盟介绍的request_min_power',
  `min_user_level` int(10) DEFAULT '0' comment '联盟介绍的request_min_user_level',
  `min_city_level` int(10) DEFAULT '0' comment '联盟介绍的request_min_city_level',
  
  `request_id` bigint(20) DEFAULT '0' comment '联盟日程的request_id',
  `agenda_type` int(5) DEFAULT '0' comment '联盟日程,0:新建,1:更新',
  `title` varchar(150) DEFAULT '0' comment '联盟日程的title',
  `request_time` int(10) DEFAULT '0' comment '联盟日程的request_id',
  `need_offline_msg` boolean DEFAULT false comment '联盟介绍的request_need_offline_msg',
  `alliance_id` bigint(20) DEFAULT '0' comment '联盟id',

  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 comment='个人签名/联盟宣言/联盟日程的人工审核';
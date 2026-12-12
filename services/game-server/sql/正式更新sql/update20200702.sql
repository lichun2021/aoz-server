CREATE TABLE `manual_audit_cache` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增且唯一',
  `user_id` bigint NOT NULL COMMENT '发送者的user_id',
  `audit_type` int NOT NULL COMMENT '类型,个人签名=1,联盟介绍=2,联盟日程=3',
  `send_time` int DEFAULT '0' COMMENT '本表中缓存的邮件尚未发送,此字段并未赋值',
  `content_str` varchar(10000) DEFAULT NULL COMMENT 'base64后的聊天内容',
  `blocked` tinyint(1) DEFAULT '0' COMMENT '是否被智滤宝拦截',
  `processed` tinyint(1) DEFAULT '0' COMMENT '该行是否已被人工审核处理',

  `language` int DEFAULT '0' COMMENT '联盟介绍的request_language',
  `announcement` varchar(10000) DEFAULT NULL COMMENT '联盟介绍的request_announcement',
  `name` varchar(1000) DEFAULT NULL COMMENT '联盟介绍的request_name',
  `short_name` varchar(45) DEFAULT NULL COMMENT '联盟介绍的request_short_name',
  `need_verify` tinyint(1) DEFAULT '0' COMMENT '联盟介绍的request_need_verify',
  `min_power` bigint DEFAULT '0' COMMENT '联盟介绍的request_min_power',
  `min_user_level` int DEFAULT '0' COMMENT '联盟介绍的request_min_user_level',
  `min_city_level` int DEFAULT '0' COMMENT '联盟介绍的request_min_city_level',

  `request_id` bigint DEFAULT '0' COMMENT '联盟日程的request_id',
  `agenda_type` int DEFAULT '0' COMMENT '新建=0,更新=1',
  `title` varchar(150) DEFAULT '0' COMMENT '联盟日程的title',
  `request_time` int DEFAULT '0' COMMENT '联盟日程的request_id',
  `need_offline_msg` tinyint(1) DEFAULT '0' COMMENT '联盟介绍的request_need_offline_msg',
  `alliance_id` bigint DEFAULT '0' COMMENT '联盟id',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='个人签名/联盟宣言/联盟日程的人工审核缓存';

CREATE TABLE `mail_audit_failed` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `sender` bigint NOT NULL,
  `receiver` bigint NOT NULL,
  `mail_type` int NOT NULL,
  `send_time` int NOT NULL,
  `title` bigint NOT NULL DEFAULT '0',
  `content` bigint NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `audit_type` int DEFAULT '0' COMMENT'审核类型,个人签名=1,联盟宣言=2,联盟日程=3',
  `content_str` varchar(1000) DEFAULT NULL COMMENT '被审核的内容',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核不通过后发邮件告知玩家';

CREATE TABLE `payment_package_free_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL ,
  `payment_channel` varchar(45) DEFAULT NULL comment '礼包对应的渠道号',  
  `mojo` int(11) DEFAULT NULL comment '钻石',
  `create_time` bigint(20) DEFAULT NULL comment '创建时间',
  `package_activity` bigint(20) DEFAULT NULL comment '礼包对应的活动id',
  `package_rewards` varchar(1000) DEFAULT NULL comment '礼包包含的奖励道具列表',
  `gid` int(11) DEFAULT NULL comment '礼包gid',
  `server_id` int(11) DEFAULT '0' comment '服务器id',
  `item_mojo` int(11) DEFAULT '0' comment '礼包道具的mojo价值',
  `package_type` int(11) DEFAULT '0' comment '礼包配置里面的礼包类型',  
  `city_level` int(11) DEFAULT '0' comment '支付时候的成功等级',
  `user_level` int(11) DEFAULT '0' comment '支付时候的玩家等级',
  `act_name` varchar(500) DEFAULT NULL comment '活动名称',
  `ip` varchar(500) DEFAULT NULL comment '支付时候的IP', 
  `device_id` varchar(500) DEFAULT NULL comment '支付时候的设备id',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`,`package_activity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='免费礼包的领取记录';

CREATE TABLE `user_antibot_captcha` (
  `user_id` bigint(20) NOT NULL,
  `captcha_token` varchar(100) DEFAULT NULL comment '当前生成的验证码',
  `last_captcha_time` bigint(20) DEFAULT NULL comment '验证码生成时间',
  `count` int(11) DEFAULT NULL comment '当天生成验证码的次数',
  `refresh_time` bigint(20) DEFAULT NULL comment '刷新验证码次数的时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='反机器人的验证码数据表';

CREATE TABLE `user_antibot_captcha_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `user_name` varchar(100) DEFAULT NULL comment '玩家名字',
  `event_name` varchar(100) DEFAULT NULL comment '相关事件的名字. createToken: 触发验证码; checkSuccess: 验证成功; checkFail: 验证失败; refresh: 刷新验证码; kickout: 服务器将玩家踢出',
  `event_time` bigint(20) DEFAULT '0' comment '事件发生事件',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `event_time` (`event_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='反机器人验证码日志';


ALTER TABLE `user_feed_box_activity` 
ADD COLUMN `level_reward` VARCHAR(2000) NOT NULL AFTER `unlock_mojo_level`,
ADD COLUMN `unlock_level_reward` VARCHAR(2000) NOT NULL AFTER `level_reward`;



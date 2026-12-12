CREATE TABLE `verified_code_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `phone` varchar(45) DEFAULT NULL,
  `channel_user_id` varchar(45) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT '0',
  `verification_code` varchar(45) DEFAULT NULL,
  `send_code_time` bigint(20) DEFAULT '0',
  `response` longtext,
  PRIMARY KEY (`id`),
  KEY `phone` (`phone`),
  KEY `channel_user_id` (`channel_user_id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `verified_code` (  -- 因为验证码逻辑规则有点复杂,老项目wao不用这张表;如果是新游戏,验证码存储在中心库,不存储在游戏库,可以用这张表
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `phone` varchar(45) DEFAULT NULL,
  `channel_user_id` varchar(45) DEFAULT NULL,
  `verification_code` varchar(45) DEFAULT NULL,
  `last_send_code_time` bigint(20) DEFAULT '0',
  `send_count` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `phone` (`phone`),
  KEY `channel_user_id` (`channel_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `phone` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `phone` varchar(45) DEFAULT NULL,
  `channel_user_id` varchar(45) DEFAULT NULL,
  `status` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `phone_UNIQUE` (`phone`),
  KEY `phone` (`phone`),
  KEY `channel_user_id` (`channel_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
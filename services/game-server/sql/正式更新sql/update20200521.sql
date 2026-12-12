ALTER TABLE `alliance_chat` 
ADD COLUMN `v1` VARCHAR(1000) NULL AFTER `city_war_point`,
ADD COLUMN `v2` VARCHAR(1000) NULL AFTER `v1`,
ADD COLUMN `v3` VARCHAR(1000) NULL AFTER `v2`;

CREATE TABLE `mail_single_chat_audit` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `sender_info` varchar(1000) DEFAULT NULL,
  `receiver_info` varchar(1000) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `content_str` varchar(10000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `message_audit_check_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `message_type` varchar(100) DEFAULT NULL,
  `message` varchar(10000) DEFAULT NULL,
  `check_type` varchar(100) DEFAULT NULL,
  `check_result` varchar(100) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`),
  KEY `create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
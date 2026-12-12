CREATE TABLE `user_platform_bind` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `user_token` text,
  `bind_channel` varchar(255) DEFAULT '',
  `channel_user_id` varchar(1000) DEFAULT '',
  `public_key_url` text,
  `bundle_id` text,
  `log_str` TEXT NULL DEFAULT NULL,
  `log_time` bigint(20) NOT NULL DEFAULT '0',
  `log_date` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext` 
ADD COLUMN `open_server_auth_channels` VARCHAR(200) NULL DEFAULT '';

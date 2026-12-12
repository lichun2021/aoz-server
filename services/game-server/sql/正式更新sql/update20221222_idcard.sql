CREATE TABLE `identity_auth_ban` (
	`id` bigint(20) NOT NULL AUTO_INCREMENT,
	`user_id` bigint(20) NOT NULL,
	`name` varchar(45) DEFAULT NULL,
	`num` varchar(100) DEFAULT NULL,
	PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`),
    KEY `name` (`name`),
    KEY `num` (`num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
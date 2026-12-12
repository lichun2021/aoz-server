CREATE TABLE `user_bind_idcard_vn` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `auth_key` varchar(45) DEFAULT NULL,
   `name` varchar(45) DEFAULT NULL,
   `password` varchar(45) DEFAULT NULL,
   `verify` tinyint(1) DEFAULT '0',
   PRIMARY KEY (`id`),
   UNIQUE KEY `auth_key_UNIQUE` (`auth_key`),
   UNIQUE KEY `name_UNIQUE` (`name`)
 ) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;
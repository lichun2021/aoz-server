CREATE TABLE `fb_bind_channel` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `app_id` varchar(100) DEFAULT NULL,
   `ch_uid` varchar(100) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `app_uid` (`app_id`,`ch_uid`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
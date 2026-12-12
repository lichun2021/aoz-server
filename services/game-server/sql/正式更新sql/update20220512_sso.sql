CREATE TABLE `user_access_sso` (
   `id` bigint(20) NOT NULL,
   `access_time` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `access_time` (`access_time`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_bind_idcard_vn` 
ADD INDEX `auth` (`auth_key` ASC);
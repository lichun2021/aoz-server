CREATE TABLE `decorate_item` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT '0',
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT '0',
   `count` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_building` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT '0',
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT '0',
   `x` int(11) DEFAULT '0',
   `y` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_power_stat` 
ADD COLUMN `decorate` INT(11) NULL DEFAULT 0;

ALTER TABLE `user_power_record` 
ADD COLUMN `decorate` INT(11) NULL DEFAULT 0;

ALTER TABLE `user_info_ext` 
ADD COLUMN `init_deco` TINYINT NULL DEFAULT 0,
ADD COLUMN `deco_guide` INT(11) NULL DEFAULT 0;

CREATE TABLE `operate_sea_shop2_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  `count` int(11) DEFAULT '0',
  `price` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

ALTER TABLE `troop_info` 
ADD COLUMN `black_land` INT(11) NULL DEFAULT 1 AFTER `count`;

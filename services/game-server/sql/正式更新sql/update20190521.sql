ALTER TABLE `equip_info`
ADD COLUMN `wear` tinyint(1) DEFAULT '0';


ALTER TABLE `user_info`
ADD COLUMN `pcoin` int(11) NOT NULL DEFAULT '0'  AFTER `zcoin` ;

CREATE TABLE `diamond_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `equip_info`
ADD COLUMN `diamond0` int(11) NOT NULL DEFAULT '0'  AFTER `count` ,
ADD COLUMN `diamond1` int(11) NOT NULL DEFAULT '0'  AFTER `diamond0` ,
ADD COLUMN `diamond2` int(11) NOT NULL DEFAULT '0'  AFTER `diamond1` ;

ALTER TABLE `user_info_ext`
ADD COLUMN  `send_equip_diamond_open` int(11) NOT NULL DEFAULT '0'  AFTER `sso_server_id`;


CREATE TABLE `mail_equip_diamod_open` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
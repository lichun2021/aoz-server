ALTER TABLE `broadcast_mail`
ADD COLUMN `photo_banner` varchar(500) DEFAULT '' AFTER `is_remove`,
ADD COLUMN `photo_content` varchar(500) DEFAULT '' AFTER `photo_banner`,
ADD COLUMN `castle_lv1` int DEFAULT '-1' AFTER `photo_content`,
ADD COLUMN `castle_lv2` int DEFAULT '999' AFTER `castle_lv1`;

CREATE TABLE `user_bind_giftcard` (
  `user_id` bigint(20) NOT NULL,
  `device_id` varchar(45) NOT NULL,
  `cash` float NOT NULL COMMENT '福利卡面值',
  `balance` float NOT NULL DEFAULT '0' COMMENT '余额',
  `active_time` int(11) NOT NULL DEFAULT '0' COMMENT '开卡时间',
  `group_id` bigint(20) DEFAULT NULL,
  `cumulative_consume` float NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='福利号';

CREATE TABLE `user_bind_giftcard_group` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL,
  `time` bigint(20) NOT NULL DEFAULT '0' COMMENT '时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8 COMMENT='福利号';
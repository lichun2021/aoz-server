ALTER TABLE `operate_sea_shop2_log` 
ADD COLUMN `op_type` INT(11) NULL DEFAULT 1 AFTER `price`;

CREATE TABLE `mail_alliance_level_up` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `level` int(11) unsigned DEFAULT '0',
  `member_max_count` int(11) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

UPDATE `artifact_boss_act` set end_time = end_time + 24 * 3600 * 1000 where end_time = 1548892800000;
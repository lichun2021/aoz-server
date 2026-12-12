
CREATE TABLE `user_td_endless_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `week_start_time` int(11) DEFAULT NULL,
  `max_score` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`week_start_time`),
  KEY `week` (`week_start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_td_endless_log` 
ADD COLUMN `skip_fight` TINYINT(4) NULL DEFAULT 0 AFTER `cheater`;

CREATE TABLE `server_bind_phone` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `phone` varchar(45) DEFAULT '',
  `bind_time` bigint(20) unsigned NOT NULL,
  `bind_num` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_army` 
ADD COLUMN `zombie_hospital_reset` INT NULL DEFAULT 0 ;


CREATE TABLE `simulator_user_log` (
  `id` bigint(20) NOT NULL,
  `log_time` int(11) DEFAULT NULL,
  `confirm_time` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  `ip` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `time` (`log_time`,`confirm_time`),
  KEY `ip` (`ip`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8
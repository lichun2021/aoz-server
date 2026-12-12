ALTER TABLE `troop_info` 
CHANGE COLUMN `soldiers` `soldiers` VARCHAR(2000) NULL DEFAULT NULL ;

CREATE TABLE `user_apps_flyer_conversion_data` (
   `user_id` bigint(20) NOT NULL,
   `media_source` varchar(100) DEFAULT NULL,
   `campaign` varchar(100) DEFAULT NULL,
   `campaign_id` varchar(100) DEFAULT NULL,
   `adgroup` varchar(100) DEFAULT NULL,
   `adgroup_id` varchar(100) DEFAULT NULL,
   `conversion_data` text,
   PRIMARY KEY (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `operate_power_log` 
ADD COLUMN `decorate` BIGINT(20) NULL DEFAULT 0 AFTER `zombie_gene`;
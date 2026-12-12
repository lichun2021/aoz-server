ALTER TABLE `broadcast_mail`
ADD COLUMN `photo_banner` varchar(500) DEFAULT '' AFTER `sub_channel`,
ADD COLUMN `photo_content` varchar(500) DEFAULT '' AFTER `photo_banner`,
ADD COLUMN `castle_lv1` int DEFAULT '-1' AFTER `photo_content`,
ADD COLUMN `castle_lv2` int DEFAULT '999' AFTER `castle_lv1`;

ALTER TABLE `mail_sys`
ADD COLUMN `photo_banner` varchar(500) DEFAULT '',
ADD COLUMN `photo_content` varchar(500) DEFAULT '';

ALTER TABLE `alliance` 
CHANGE COLUMN `short_name` `short_name` VARCHAR(45) NULL DEFAULT NULL ;

ALTER TABLE `user_cumulative_login_act` 
ADD UNIQUE INDEX `idx_uid_actId` (`user_id` ASC, `activity_id` ASC),
DROP INDEX `idx_uid` ;

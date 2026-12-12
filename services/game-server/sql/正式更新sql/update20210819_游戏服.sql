ALTER TABLE `payment_record` DROP INDEX `user_id` ,ADD INDEX `user_activity` (`user_id`, `package_activity`);

ALTER TABLE `mail_alliance_boss_pve` CHANGE COLUMN `attackers_tech` `attackers_tech` VARCHAR(2000) NOT NULL DEFAULT '' ;

ALTER TABLE `mail_pve` CHANGE COLUMN `attackers_tech` `attackers_tech` VARCHAR(2000) NOT NULL DEFAULT '' ;

ALTER TABLE `mail_pve_world_boss` CHANGE COLUMN `attackers_tech` `attackers_tech` VARCHAR(2000) NOT NULL DEFAULT '' ;
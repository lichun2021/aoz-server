ALTER TABLE `valley_war_user` 
ADD COLUMN `titan_power_list` VARCHAR(1000) NULL DEFAULT NULL;

ALTER TABLE `valley_formation` 
ADD COLUMN `titan_power_list` VARCHAR(1000) NULL DEFAULT NULL;

ALTER TABLE `valley_war_node` 
ADD COLUMN `titan_power_list` VARCHAR(1000) NULL DEFAULT NULL;

ALTER TABLE `valley_war_spy_info` 
ADD COLUMN `power` INT(11) NULL DEFAULT '0';
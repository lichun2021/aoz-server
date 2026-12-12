ALTER TABLE `mail_hospital_full` 
ADD COLUMN `massacre_to_death` INT(10) NULL DEFAULT 0 AFTER `wounded_to_death`;

ALTER TABLE `mail_pvp` 
ADD COLUMN `massacre` TINYINT(1) NULL DEFAULT '0' AFTER `loc_refugee_remain`,
ADD COLUMN `massacre_count` INT(11) NULL DEFAULT '0' AFTER `massacre`;

ALTER TABLE `troop_info` 
ADD COLUMN `node_size` INT(11) NULL DEFAULT 0 AFTER `path_nodes`;

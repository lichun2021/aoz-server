ALTER TABLE `alli_pve_battle_report_result` 
CHANGE COLUMN `attackers` `attackers` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `defenders` `defenders` MEDIUMTEXT NULL DEFAULT NULL ;
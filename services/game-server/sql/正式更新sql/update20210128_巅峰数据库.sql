ALTER Table `troop_info` 
ADD COLUMN titan_battle_info varchar(5000) DEFAULT NULL;

ALTER TABLE `cross_user_army` 
ADD COLUMN `titan_battle_info` VARCHAR(1000) NULL DEFAULT '' AFTER `magics`;

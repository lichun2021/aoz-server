ALTER TABLE `mail_pvp` 
CHANGE COLUMN `zombie_hospital_users` `zombie_hospital_users` VARCHAR(8000) NULL DEFAULT '' ;

ALTER TABLE `alli_battle_flag_alliance` ADD INDEX `war_id` (`war_id` ASC) , ADD INDEX `alliance_id` (`alliance_id` ASC) ;
ALTER TABLE `alli_battle_flag_user` ADD INDEX `war_id` (`war_id` ASC) , ADD INDEX `alliance_id` (`alliance_id` ASC) , ADD INDEX `user_id` (`user_id` ASC) ;


ALTER TABLE `user_tower_defence_level` 
DROP COLUMN `min_pass_time`,
ADD COLUMN `pass_city_level` INT NULL AFTER `reward_star`,
ADD COLUMN `pass_fight_count` INT NULL AFTER `pass_city_level`,
ADD COLUMN `pass_3star_fight_count` INT NULL AFTER `pass_fight_count`,
ADD COLUMN `pass_add_tech_total` INT NULL AFTER `pass_3star_fight_count`;

ALTER TABLE `user_tower_defence_log` 
ADD COLUMN `wave` INT NULL AFTER `summary`,
ADD COLUMN `client_add_tech` INT NULL AFTER `wave`,
ADD COLUMN `server_add_tech` INT NULL AFTER `client_add_tech`,
ADD COLUMN `max_normal_level` INT NULL AFTER `server_add_tech`,
ADD COLUMN `normal_level_star` INT NULL AFTER `max_normal_level`,
ADD COLUMN `max_diff_level` INT NULL AFTER `normal_level_star`,
ADD COLUMN `diff_level_star` INT NULL AFTER `max_diff_level`,
CHANGE COLUMN `pass_time` `pass_time` FLOAT NULL DEFAULT '0' ,
ADD INDEX `create_time` (`create_time` ASC);
;

ALTER TABLE `user_tower_defence_log` 
CHANGE COLUMN `pass_time` `fight_time` FLOAT NULL DEFAULT '0' ;
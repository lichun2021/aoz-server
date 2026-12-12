delete from system_conf where `name` = 'new_hero_recruit_time';
INSERT INTO `system_conf` (`name`, long_value1) VALUES ('new_hero_recruit_time', '1640995200000');

ALTER TABLE `hero_officer` 
ADD COLUMN `hero_training0` INT(11) NULL DEFAULT 0 AFTER `hero_fight5`,
ADD COLUMN `hero_training1` INT(11) NULL DEFAULT 0 AFTER `hero_training0`;
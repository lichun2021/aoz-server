UPDATE `server_valve` SET `is_open_attack_flag` = '1' WHERE `server_id` > 0;
ALTER TABLE `server_valve`
CHANGE COLUMN `is_open_attack_flag` `is_open_attack_flag` INT(11) NULL DEFAULT 1 ;


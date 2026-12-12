ALTER TABLE `server_valve` ADD COLUMN `identity_auth_url` VARCHAR(100) NULL DEFAULT '' ;
ALTER TABLE `server_valve` ADD COLUMN `identity_auth_lvl` INT(11) NULL DEFAULT 0 ;
ALTER TABLE `server_valve` 
ADD COLUMN `web_pay_country` VARCHAR(1000) NULL DEFAULT '' AFTER `web_pay_channel`;

ALTER TABLE `server_valve` ADD COLUMN `is_log_rally_record` INT NOT NULL DEFAULT 1 ;

ALTER TABLE `server_shield` ADD COLUMN `active_day` INT(10) NULL DEFAULT 7 ;
ALTER TABLE `server_valve` ADD COLUMN `bind_phone_url` VARCHAR(100) NULL DEFAULT '' ;

UPDATE `activity`.`server_valve` SET `bind_phone_url`='http://phone.server.agooforigins.cn' WHERE `server_id`>='0';
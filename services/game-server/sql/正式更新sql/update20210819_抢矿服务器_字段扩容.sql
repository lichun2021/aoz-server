ALTER TABLE `cross_mine_user_effect` CHANGE COLUMN `effects` `effects` VARCHAR(3000) NULL DEFAULT NULL ;

ALTER TABLE `cross_mine_server_msg_log` CHANGE COLUMN `msg_data` `msg_data` VARBINARY(30000) NULL DEFAULT NULL ;

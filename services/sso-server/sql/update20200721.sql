ALTER TABLE `user_account` 
ADD COLUMN `register_ip_country` VARCHAR(100) NULL DEFAULT NULL AFTER `country_code`,
ADD COLUMN `register_ip` VARCHAR(100) NULL DEFAULT NULL AFTER `register_ip_country`,
ALGORITHM=INPLACE, LOCK=NONE;
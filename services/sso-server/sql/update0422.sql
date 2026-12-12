ALTER TABLE `upgrade_config` 
ADD COLUMN `language` VARCHAR(100) NULL AFTER `channel`;

ALTER TABLE `user_account` 
ADD COLUMN `language` INT NULL DEFAULT 0  AFTER `review_pop`;
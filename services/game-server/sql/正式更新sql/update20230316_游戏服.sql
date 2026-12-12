ALTER TABLE `user_dungeon_pay_detail` 
  ADD COLUMN `refresh_buff_times` INT(11) DEFAULT 0 NULL COMMENT 'buff刷新次数' AFTER `buff_data` ;

ALTER TABLE `payment_order` 
  ADD COLUMN `display_currency` VARCHAR (200) NULL DEFAULT '';

ALTER TABLE `payment_record` 
  ADD COLUMN `display_currency` VARCHAR (200) NULL DEFAULT '';


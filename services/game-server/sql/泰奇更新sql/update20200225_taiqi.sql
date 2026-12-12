ALTER TABLE `user_info` 
ADD COLUMN `login_channel_taiqi` VARCHAR(45) NULL AFTER `login_channel`,
ADD COLUMN `register_channel_taiqi` VARCHAR(45) NULL AFTER `login_channel_taiqi`;

ALTER TABLE `payment_record` 
ADD COLUMN `payment_channel_taiqi` VARCHAR(45) NULL AFTER `payment_channel`;

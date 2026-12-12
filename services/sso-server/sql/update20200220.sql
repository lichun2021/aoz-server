ALTER TABLE `user_account` 
ADD COLUMN `channel_taiqi` VARCHAR(45) NULL AFTER `register_channel`,
ADD COLUMN `register_channel_taiqi` VARCHAR(45) NULL AFTER `channel_taiqi`,ALGORITHM=INPLACE, LOCK=NONE;

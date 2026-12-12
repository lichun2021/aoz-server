ALTER TABLE `success_record` 
ADD COLUMN `payment_channel_taiqi` VARCHAR(45) NULL AFTER `refund_time`,ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE `user_flame_log_payment` 
ADD COLUMN `refund_flame` INT DEFAULT 0 AFTER `sync_state`,
ADD COLUMN `refund_free_flame` INT DEFAULT 0 AFTER `refund_flame`,
ADD COLUMN `refund_gm_flame` INT DEFAULT 0 AFTER `refund_free_flame`;
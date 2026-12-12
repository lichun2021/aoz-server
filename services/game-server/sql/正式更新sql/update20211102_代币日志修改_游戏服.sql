ALTER TABLE `payment_refund_flame` 
ADD COLUMN `refund_flame` INT NULL AFTER `extra_rareearth`,
ADD COLUMN `refund_free_flame` INT NULL AFTER `refund_flame`,
ADD COLUMN `refund_gm_flame` INT NULL AFTER `refund_free_flame`;

ALTER TABLE `user_flame_log` 
ADD COLUMN `refund_flame` INT NULL AFTER `sync_state`,
ADD COLUMN `refund_free_flame` INT NULL AFTER `refund_flame`,
ADD COLUMN `refund_gm_flame` INT NULL AFTER `refund_free_flame`;
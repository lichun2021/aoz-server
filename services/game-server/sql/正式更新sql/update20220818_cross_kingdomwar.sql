ALTER TABLE `three_kingdom_break_log`
ADD COLUMN `user_id` BIGINT(20) NULL DEFAULT 0 AFTER `inspire_id`,
ADD INDEX `idx_act_uid` (`act_id` ASC, `timestamp` ASC, `user_id` ASC);

ALTER TABLE `user_lucky_draw_activity`
    ADD COLUMN `special2_taken_count` VARCHAR(1000)     NULL AFTER `special_taken_count`,
    ADD COLUMN `special_pool_id`      INT(11) DEFAULT 0 NULL AFTER `special2_taken_count`;
ALTER TABLE `user_lucky_draw_special_log`
    ADD COLUMN `pool_id` INT(11) DEFAULT 0 NULL AFTER `multiple`;
ALTER TABLE `activity_lucky_draw_select_stat`
    ADD COLUMN `pool_id` INT(11) DEFAULT 0 NULL AFTER `gid`,
    DROP KEY `activity_pos`,
    ADD UNIQUE KEY `activity_pos` (`activity_id`, `pool_id`, `select_pos`);
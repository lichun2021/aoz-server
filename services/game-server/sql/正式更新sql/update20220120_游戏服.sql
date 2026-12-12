ALTER TABLE `user_connect_line_data`
ADD COLUMN `star_num` INT NULL DEFAULT 0 AFTER `lvl_rwds`;
ALTER TABLE `user_connect_line_task_act`
ADD COLUMN `cur_stage` INT(11) NULL DEFAULT '1' AFTER `last_login_day`;

ALTER TABLE `topic_info`
ADD COLUMN `bighit` VARCHAR(100) NULL AFTER `emoji`;

ALTER TABLE `user_info_ext` 
ADD COLUMN `tutorial_index` INT NOT NULL DEFAULT 0;

ALTER TABLE `user_connect_line_task_act`
ADD COLUMN `last_stage` INT(11) NULL DEFAULT 1 AFTER `cur_stage`;
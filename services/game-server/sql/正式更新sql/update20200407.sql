ALTER TABLE `user_info_ext` 
ADD COLUMN `ali_stage_task_can_reward` varchar(2000) DEFAULT '' AFTER `ali_stage_task_finished`;


ALTER TABLE `user_switch` 
ADD COLUMN `assistant_list` varchar(2000) DEFAULT '' AFTER `bvc`;

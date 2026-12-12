ALTER TABLE `user_new_lottery_activity` ADD finish_new_tips varchar(100) DEFAULT NULL AFTER big_reward;
ALTER TABLE `user_alliance_treasure` ADD finish_new_tips varchar(100) DEFAULT NULL AFTER first_appear;
ALTER TABLE `group_purchasing_user_score` ADD finish_new_tips varchar(100) DEFAULT NULL AFTER popup;
ALTER TABLE `user_monopoly_act_info` ADD finish_new_tips varchar(100) DEFAULT NULL AFTER stage_status;
ALTER TABLE `user_et_activity` ADD COLUMN `challenge_count` INT(11) DEFAULT 0 NULL COMMENT '挑战次数' AFTER `preference`; 
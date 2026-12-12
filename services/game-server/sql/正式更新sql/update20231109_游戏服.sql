
ALTER TABLE `user_fifth_anniversary_give_flower_activity` ADD charm_reward_level varchar(500) DEFAULT NULL AFTER reward_level;
ALTER TABLE `user_fifth_anniversary_give_flower_activity` ADD finish_new_tips varchar(500) DEFAULT NULL AFTER charm_reward_level;
ALTER TABLE `user_fifth_anniversary_give_flower_activity` ADD finish_charm_new_tips varchar(500) DEFAULT NULL AFTER finish_new_tips;
ALTER TABLE `user_fifth_anniversary_give_flower_activity` ADD guide tinyint(4) DEFAULT NULL AFTER enter;
alter table fifth_anniversary_give_flower_mail modify `reward` varchar(2000);
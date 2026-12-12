ALTER TABLE `user_incity_td_info` ADD COLUMN `cur_level` int(11) DEFAULT '1' AFTER `secret_key`;
ALTER TABLE `user_incity_td_log` ADD COLUMN `cur_level` int(11) DEFAULT '0' AFTER `point`;
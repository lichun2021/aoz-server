ALTER TABLE `mail_spy_active` 
ADD COLUMN `zombie_tech` text AFTER `user_tech`;


ALTER TABLE `user_info` 
ADD COLUMN `magic_crystal` int(11) DEFAULT '0' AFTER `endless_coin`;
ALTER TABLE `user_info_ext` 
ADD COLUMN `user_name_cd` INT(11) DEFAULT 0 NULL COMMENT '重置玩家名CD' AFTER `deco_guide`;

ALTER TABLE `titan` 
ADD COLUMN `name_cd` INT(11) DEFAULT 0 NULL COMMENT 'gmt设置的改名cd' AFTER `wear_skin`;

ALTER TABLE `mail_co` 
ADD COLUMN `collect` INT(10) NULL DEFAULT 0 AFTER `send_time`;
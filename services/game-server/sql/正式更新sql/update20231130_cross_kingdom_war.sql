ALTER TABLE `valley_war_user`
ADD COLUMN `win_count` INT(11) NULL DEFAULT '0';

ALTER TABLE `valley_battle_log`
ADD COLUMN `win_count` INT(11) NULL DEFAULT '0';

ALTER TABLE `give_flower_user_score`
ADD COLUMN `free_score` int(10) DEFAULT 0 after `group_id`;
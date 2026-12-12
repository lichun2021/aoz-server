ALTER TABLE `user_power_improve_act_rank`
ADD COLUMN `rank_rewarded` TINYINT(1) NOT NULL DEFAULT 0 AFTER `power_record`;
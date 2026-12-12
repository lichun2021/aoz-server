ALTER TABLE `user_world_boss_activity` 
ADD COLUMN `activity_type` INT NULL DEFAULT 0 AFTER `last_attack_time`;

update user_world_boss_activity set activity_type=3001 where activity_type=0;

ALTER TABLE `mail_world_boss_rank` 
ADD COLUMN `activity_type` INT NULL DEFAULT 0 AFTER `rank`;
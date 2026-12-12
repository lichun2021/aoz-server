ALTER TABLE `dungeon_explorer_attack_zombie_monster_global_score`
DROP INDEX `user_activity_period` ,
ADD UNIQUE INDEX `user_activity_period` USING BTREE (`user_id`, `activity_id`, `group_id`, `period`),
DROP INDEX `score` ,
ADD INDEX `score` USING BTREE (`activity_id`, `group_id`, `period`, `score`);
;

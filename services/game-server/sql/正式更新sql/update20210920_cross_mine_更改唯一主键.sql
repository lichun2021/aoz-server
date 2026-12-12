ALTER TABLE `doomsday_cross_mine`.`team_racing_global_score`
DROP INDEX `user_activity_` ,
ADD UNIQUE INDEX `user_activity_` USING BTREE (`team_id`, `activity_id`, `group_id`, `server_id`);
;

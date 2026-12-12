ALTER TABLE `dungeon_explorer_global_score` 
ADD INDEX `rank_idx` (`activity_id` ASC, `group_id` ASC, `period` ASC, `score` ASC);
;
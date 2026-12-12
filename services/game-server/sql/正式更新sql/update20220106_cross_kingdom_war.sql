alter table `cross_star_alli_rank`
add column `honor_building_gid` int default -1,
add column `honor_building_expire_time` int default 0;

ALTER TABLE `valley_war` 
ADD INDEX `start_time` USING BTREE (`start_time`),
ADD INDEX `att_alli_id` USING BTREE (`att_alli_id`),
ADD INDEX `def_alli_id` USING BTREE (`def_alli_id`);

ALTER TABLE `valley_war_user` 
ADD INDEX `score` (`score` ASC);
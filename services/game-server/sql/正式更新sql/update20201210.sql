ALTER TABLE `alliance_boss_global_state` 
ADD COLUMN `final_wave_alliance` BIGINT NULL DEFAULT 0 comment '本周第一个通关的联盟' AFTER `has_send_unopen_mail` ,
ADD COLUMN `final_wave_time` BIGINT NULL DEFAULT 0 comment '本周第一个通关联盟的通关时间' AFTER `final_wave_alliance` ,
ADD COLUMN `final_wave_week_count` INT NULL DEFAULT -1 comment '本周前通关的周数' AFTER `final_wave_time` ;

ALTER TABLE `alliance_boss_state` 
ADD COLUMN `pass_all` TINYINT NULL DEFAULT 0 comment '联盟是否消灭了所有敌人' AFTER `current_wave` ;

ALTER TABLE `user_dungeon_explorer_act`
ADD COLUMN `update_part_num_timestamp` bigint(0) NOT NULL DEFAULT 0 COMMENT '更新碎片数目的时间戳' AFTER `all_open_status`;
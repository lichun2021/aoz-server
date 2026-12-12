ALTER TABLE `activity` 
ADD COLUMN `recommend` TINYINT NULL DEFAULT 0 AFTER `scrap`,
ADD COLUMN `recommend_begin_time` BIGINT(20) NULL DEFAULT 0 AFTER `recommend`,
ADD COLUMN `recommend_end_time` BIGINT(20) NULL DEFAULT 0 AFTER `recommend_begin_time`;

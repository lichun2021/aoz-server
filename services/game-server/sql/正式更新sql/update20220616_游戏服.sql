ALTER TABLE `titan_log`
ADD COLUMN `equip_part_gid` INT(11) NULL DEFAULT 0,
ADD COLUMN `equip_part_pre_lv` INT(11) NULL DEFAULT 0,
ADD COLUMN `equip_part_after_lv` INT(11) NULL DEFAULT 0,
ADD COLUMN `equip_skill_gid` INT(11) NULL DEFAULT 0,
ADD COLUMN `equip_skill_pre_lv` INT(11) NULL DEFAULT 0,
ADD COLUMN `equip_skill_after_lv` INT(11) NULL DEFAULT 0;

ALTER TABLE `group_purchasing_user_score` 
ADD COLUMN `popup` TINYINT NULL DEFAULT 0 AFTER `refresh_time`;

ALTER TABLE `topic_content_text_translate` 
ADD COLUMN `from_client` TINYINT NULL DEFAULT 0 AFTER `tran_text`;

ALTER TABLE `topic_comment_text_translate` 
ADD COLUMN `from_client` TINYINT NULL DEFAULT 0 AFTER `tran_text`;
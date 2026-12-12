ALTER TABLE `three_kingdom_base_destroy_log`
  ADD COLUMN `type` INT(11) DEFAULT 0 NULL AFTER `war_id`,
  ADD COLUMN `score2` BIGINT(20) DEFAULT 0 NULL AFTER `score`,
  ADD COLUMN `score3` BIGINT(20) DEFAULT 0 NULL AFTER `score2`,
  ADD COLUMN `mvp_user_name` VARCHAR(200) NULL AFTER `score3`;

ALTER TABLE `three_kingdom_war_user`
    ADD COLUMN `max_win_count_update_time` BIGINT(20) DEFAULT 0 NULL AFTER `open_dice_count`,
    ADD COLUMN `max_win_count` INT(11) DEFAULT 0 NULL AFTER `max_win_count_update_time`; 
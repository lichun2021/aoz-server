


ALTER TABLE `operate_tk_war_log`
ADD COLUMN `turn_node_score` INT(11) NULL DEFAULT 0 AFTER `be_break_num`,
ADD COLUMN `open_dice_score` INT(11) NULL DEFAULT 0 AFTER `turn_node_score`,
ADD COLUMN `refresh_dice_score` INT(11) NULL DEFAULT 0 AFTER `open_dice_score`;

alter table user_alliance_bounty
    add last_update_time_int int default 0 null;

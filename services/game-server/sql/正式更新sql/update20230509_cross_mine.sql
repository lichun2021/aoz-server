ALTER TABLE `incity_war_global_score`
    ADD COLUMN `icon`          BIGINT(20)   NULL AFTER `user_name`,
    ADD COLUMN `custom_icon`   BIGINT(20)   NULL AFTER `icon`,
    ADD COLUMN `icon_box`      INT(11)      NULL AFTER `custom_icon`,
    ADD COLUMN `alliance_name` VARCHAR(100) NULL AFTER `alliance_id`;

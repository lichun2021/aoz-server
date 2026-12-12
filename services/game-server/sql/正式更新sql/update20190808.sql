ALTER TABLE `topic_comment_text` 
ADD COLUMN `date_id` INT NULL DEFAULT 0 AFTER `at_user_id`,
ADD COLUMN `topic_id` BIGINT NULL DEFAULT 0 AFTER `date_id`,
ADD COLUMN `gif` INT NULL DEFAULT 0 AFTER `topic_id`;

ALTER TABLE `user_accumulate_payment_item_act` 
ADD COLUMN `take_rewards` VARCHAR(1000) NULL AFTER `take_reward`;

ALTER TABLE `user_info_ext` 
ADD COLUMN `client_touch` int(10) DEFAULT '-1' AFTER `send_equip_diamond_open`,
ADD COLUMN `client_power` int(10) DEFAULT '-1' AFTER `client_touch`;


ALTER TABLE `hero_active_skill`
ADD COLUMN `hero_id`  bigint(20) NOT NULL DEFAULT '0' AFTER `user_id`;

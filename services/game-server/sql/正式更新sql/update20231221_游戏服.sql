ALTER TABLE `user_bind_phone` CHANGE COLUMN `bind_phones` `bind_phones` VARCHAR(1000) NULL DEFAULT ''; 

ALTER TABLE `user_anniversary_act` ADD COLUMN `pop_count` INT(11) DEFAULT 0 NOT NULL COMMENT '当日累计弹出次数' AFTER `last_pop_time`; 
CREATE TABLE `uranium_card` (
   `user_id` bigint(20) NOT NULL,
   `start_time` bigint(20) DEFAULT NULL,
   `end_time` bigint(20) DEFAULT NULL,
   `last_reward_time` bigint(20) DEFAULT NULL,
   PRIMARY KEY (`user_id`),
   UNIQUE KEY `user_id_UNIQUE` (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext` 
ADD COLUMN `uraniumcard_popup` TINYINT NOT NULL DEFAULT 0 AFTER `minimap_guide`;

ALTER TABLE `payment_refund_flame` 
CHANGE COLUMN `order_info` `order_info` TEXT,
CHANGE COLUMN `detail_info` `detail_info` TEXT;
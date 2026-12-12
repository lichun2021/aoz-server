ALTER TABLE `popularity_change_log` 
ADD INDEX `user` (`user_id` ASC),
ADD INDEX `alliance` (`alliance_id` ASC);


CREATE TABLE `alliance_popularity_history_reward_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `time` bigint(20) DEFAULT NULL,
  `month_popularity` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `alliance_chat` 
CHANGE COLUMN `v1` `v1` TEXT NULL DEFAULT NULL ;
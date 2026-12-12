CREATE TABLE `alliance_recharge_activity` (
  `id` bigint(20) NOT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `recharge_count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_alliance_recharge_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `recharge_logs` varchar(5000) DEFAULT '0',
  `reward_logs` varchar(500) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `alliance_recharge_activity` 
ADD COLUMN `create_time` int(11) DEFAULT '0' AFTER `recharge_count`;

alter table `alliance_recharge_activity` modify `id` bigint(20) unsigned NOT Null auto_increment;

ALTER TABLE `alliance_recharge_activity` 
ADD COLUMN `recharge_logs` varchar(5000) DEFAULT NULL AFTER `create_time`;

ALTER TABLE `user_alliance_recharge_activity` DROP COLUMN `recharge_logs`;

ALTER TABLE `alliance_recharge_activity` 
ADD COLUMN `reward_logs` varchar(5000) DEFAULT NULL AFTER `recharge_logs`;
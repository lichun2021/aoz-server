ALTER TABLE `user_first_pay_activity` 
ADD COLUMN `month_card` int(11) DEFAULT '0' AFTER `reward_time`,
ADD COLUMN `fade_card` int(11) DEFAULT '0' AFTER `month_card`;

CREATE TABLE `user_batch_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `operation_type` int(11) DEFAULT '0',
  `value` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `alliance_batch_operation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `operation_type` int(11) DEFAULT '0',
  `value` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `user_building` 
ADD COLUMN `history_flag` int(11) DEFAULT '0' AFTER `unharvests`,
ADD COLUMN `history_cost` varchar(1000) NOT NULL AFTER `history_flag`;

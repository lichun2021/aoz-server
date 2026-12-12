CREATE TABLE `user_anti_indulged` (
  `user_id` bigint(20) NOT NULL,
  `refresh_time_bj` int(11) DEFAULT NULL,
  `total_online_time` int(11) DEFAULT NULL,
  `today_online_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `user_info_ext` 
ADD COLUMN `anti_indulged` int(11) DEFAULT '0' AFTER `reward_bind_channels`;

ALTER TABLE `ios_apn`
ADD COLUMN `ge_tui_token` varchar(1000) NULL DEFAULT NULL AFTER `huawei_token`;

ALTER TABLE `user_info` 
ADD COLUMN `pi` varchar(38) DEFAULT '';
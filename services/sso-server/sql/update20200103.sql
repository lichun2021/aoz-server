ALTER TABLE `user_account_ext` 
ADD COLUMN `level4_costtime` int(11) DEFAULT '0' AFTER `user_id`,
ADD COLUMN `level4_timestamp` bigint(20) DEFAULT '0' AFTER `user_id`,
ADD COLUMN `level3_costtime` int(11) DEFAULT '0' AFTER `user_id`,
ADD COLUMN `level3_timestamp` bigint(20) DEFAULT '0' AFTER `user_id`,
ADD COLUMN `level2_costtime` int(11) DEFAULT '0' AFTER `user_id`,
ADD COLUMN `level2_timestamp` bigint(20) DEFAULT '0' AFTER `user_id`,
ADD COLUMN `level10_costtime` int(11) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level10_timestamp` bigint(20) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level9_costtime` int(11) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level9_timestamp` bigint(20) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level8_costtime` int(11) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level8_timestamp` bigint(20) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level7_costtime` int(11) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level7_timestamp` bigint(20) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level6_costtime` int(11) DEFAULT '0' AFTER `level5_costtime`,
ADD COLUMN `level6_timestamp` bigint(20) DEFAULT '0' AFTER `level5_costtime`,
ALGORITHM=INPLACE, LOCK=NONE;

INSERT INTO `system_config` (`name`, `value`) VALUES ('bundle_size', '15');
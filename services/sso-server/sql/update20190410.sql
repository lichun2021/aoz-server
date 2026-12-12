INSERT INTO `system_config` (`name`, `value`) VALUES ('check_bundle_download_0', '1');
INSERT INTO `system_config` (`name`, `value`) VALUES ('check_bundle_download_1', '1');
INSERT INTO `system_config` (`name`, `value`) VALUES ('check_bundle_download_2', '1');
ALTER TABLE `server_info` 
ADD COLUMN `check_bundle_download` TINYINT(1) NULL DEFAULT 0 AFTER `bundle_group`;

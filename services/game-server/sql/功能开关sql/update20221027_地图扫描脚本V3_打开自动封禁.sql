delete from system_conf where `name` = 'scan_bot_v3_auto_forbidden';
INSERT INTO `system_conf` (`name`,int_value1) VALUES ('scan_bot_v3_auto_forbidden', '1');
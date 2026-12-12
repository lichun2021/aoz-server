delete from system_conf where `name` = 'tk_revise_number';
INSERT INTO `system_conf` (`name`,int_value1) VALUES ('tk_revise_number', '100');

delete from system_conf where `name` = 'tk_revise_limit';
INSERT INTO `system_conf` (`name`,int_value1) VALUES ('tk_revise_limit', '200');
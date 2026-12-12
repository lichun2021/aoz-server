delete from system_conf where `name` = 'log_cross_message_time';
INSERT INTO `system_conf` (server_id,`name`,int_value1) VALUES (null, 'log_cross_message_time', '1');
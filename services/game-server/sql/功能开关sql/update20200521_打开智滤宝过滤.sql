delete from system_conf where `name` = 'message_audit_method';
INSERT INTO `system_conf` (server_id,`name`,int_value1) VALUES (null, 'message_audit_method', '3');


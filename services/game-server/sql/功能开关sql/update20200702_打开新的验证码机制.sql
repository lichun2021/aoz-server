delete from system_conf where `name` = 'anti_bot_captcha';
INSERT INTO `system_conf` (server_id,`name`,int_value1) VALUES (null, 'anti_bot_captcha', '1');
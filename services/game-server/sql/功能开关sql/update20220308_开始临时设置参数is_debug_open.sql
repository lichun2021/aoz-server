delete from system_conf where name = 'is_debug_open';
INSERT INTO `system_conf` (`name`, `int_value1`, `text_value1`) VALUES ('is_debug_open', '1', '开启测试功能,广播按照每分钟发送,结算按照5秒后立即结算');

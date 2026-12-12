-- 时空跨服性能日志是否记录消息具体内容,int_value:1 = 打开，0：关闭
replace INTO system_conf(name, int_value1) values('log_cross_message_data', 1);
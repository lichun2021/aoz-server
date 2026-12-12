alter table server_valve
    add stack_monitor int default 0 null comment '0:关闭stackMonitor, >1表示超时的毫秒数';
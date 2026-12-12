ALTER TABLE server_valve ADD ncov_type bigint(20) DEFAULT 0 NULL COMMENT '0:不处理, 1:纯CN 2:所有服';
ALTER TABLE server_valve ADD ncov_start_time bigint(20) DEFAULT 0 NULL;
ALTER TABLE server_valve ADD ncov_end_time bigint(20) DEFAULT 0 NULL;
ALTER TABLE server_valve ADD ncov_ips varchar(1000) DEFAULT '' NULL;
ALTER TABLE server_valve ADD ncov_countrys varchar(1000) DEFAULT '' NULL;

alter table server_valve
    add trust_device_time bigint default 604800000 null,
    add trust_city_time bigint default 604800000 null,
    add trust_device_channel varchar(1000) default '',
    add check_payment_order int default 1 null,
    add check_purchase_time int default 0 null;

ALTER TABLE `server_valve` 
  ADD COLUMN `incitywar_check` VARCHAR(100) DEFAULT '1,1' NULL COMMENT '城内战校验开关' AFTER `check_purchase_time`; 

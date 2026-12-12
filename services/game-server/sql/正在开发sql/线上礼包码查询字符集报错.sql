alter table code_device
    modify gift_code varchar(100) charset utf8mb4 null;

alter table code_device
    modify device_id varchar(100) charset utf8mb4 null;

alter table code_device
    charset = utf8mb4;

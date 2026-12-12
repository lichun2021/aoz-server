ALTER TABLE `server_valve`
    ADD COLUMN `opt_load_user` TINYINT(4) DEFAULT 0 NULL COMMENT '启动服务器时优化LoadUser';
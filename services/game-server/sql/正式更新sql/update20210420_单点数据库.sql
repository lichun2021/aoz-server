CREATE TABLE `bad_idfa` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `idfa` VARCHAR(500) NULL COMMENT '不能代表玩家标识的数据，例如iOS14.5以后全0的idfa形式',
  PRIMARY KEY (`id`));

ALTER TABLE `server_info` ADD COLUMN `cn_server_id` INT NULL DEFAULT 0 COMMENT 'CN服显示服务器编号' AFTER `merge_server_id`;

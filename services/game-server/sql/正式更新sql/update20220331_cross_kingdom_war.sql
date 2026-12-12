ALTER TABLE `super_carnival_war` 
ADD COLUMN `independent` TINYINT NULL DEFAULT 0 COMMENT '是否是独立于超级大循环外的跨服激战活动' AFTER `finish_time`;

CREATE TABLE `super_carnival_match` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `week_start_time` BIGINT NULL COMMENT '对应周的周一0点',
  `server_id` INT NULL COMMENT '服务器编号',
  `group_id` VARCHAR(100) NULL COMMENT '分组UUID字符串',
  `top_user_power_sum` BIGINT NULL COMMENT '排名前N的玩家战力之和',
  `last_fight_server` INT NULL COMMENT '上一次战斗的服务器编号,-1表示没有战斗\n',
  PRIMARY KEY (`id`),
  KEY `week_start_time` (`week_start_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `legend_war_flag_task`
ADD COLUMN `city_level` INT NULL DEFAULT 0 AFTER `server_id`;
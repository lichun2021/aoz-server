ALTER TABLE `expedition_war_troop` 
CHANGE COLUMN `soldiers` `soldiers` VARCHAR(2000) NULL DEFAULT NULL ;

ALTER TABLE `legend_war_troop` 
CHANGE COLUMN `soldiers` `soldiers` VARCHAR(2000) NULL DEFAULT NULL ;

ALTER TABLE `super_carnival_match` 
ADD COLUMN `war_create_time` BIGINT NULL DEFAULT 0 COMMENT '战斗被创建的时间' AFTER `last_fight_server`;

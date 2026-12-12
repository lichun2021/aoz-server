ALTER TABLE `user_info_ext`
    ADD COLUMN `attacker_power_limit` INT(11) NULL DEFAULT 0 COMMENT '防战力低于此数值的玩家骚扰';
ALTER TABLE `troop_info`
    ADD COLUMN `pre_soldier_power` BIGINT(20) NULL DEFAULT 0 COMMENT '战斗前部队的总战力';

alter table hero_officer
    add hero_training2 int default 0 null;
ALTER TABLE `user_dungeon_explorer_act` ADD COLUMN `cure_times` int(11) NOT NULL DEFAULT 0 COMMENT '已经完成的治疗次数' AFTER `update_part_num_timestamp`;

ALTER TABLE `user_dungeon_explorer_act` ADD COLUMN `fight_final_boss_times` int(11) NOT NULL DEFAULT 0 COMMENT '战斗最终boss的次数' AFTER `cure_times`;

ALTER TABLE `user_dungeon_explorer_battle_report` ADD COLUMN `final_boss_damage` bigint(20) NULL DEFAULT 0 COMMENT '最终boss伤害值' AFTER `type`;

ALTER TABLE `user_dungeon_explorer_battle_report`
ADD COLUMN `attack_cell_type` int(11) NULL DEFAULT 0 COMMENT '攻击格子的类型' AFTER `final_boss_damage`;


alter table `mail_alliance_treasure_activity_reward`
add column
`alli_name` varchar(100) DEFAULT '' COMMENT '联盟名'
after `content_str`,
add column
`alli_short_name` varchar(20) DEFAULT '' COMMENT '联盟缩写'
after `alli_name`;

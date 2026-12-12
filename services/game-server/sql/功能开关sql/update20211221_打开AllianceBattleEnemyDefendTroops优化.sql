delete from system_conf where `name` = 'fix_alliance_battle_enemy_defending_troops';
INSERT INTO `system_conf` (`name`,int_value1) VALUES ('fix_alliance_battle_enemy_defending_troops', '1');
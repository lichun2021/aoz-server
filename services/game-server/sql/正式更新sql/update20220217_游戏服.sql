ALTER TABLE `operate_valley_war_log` 
ADD COLUMN `defend_item_score` INT NULL DEFAULT 0 AFTER `compose_item`,
ADD COLUMN `inspire_score` INT NULL DEFAULT 0 AFTER `defend_item_score`,
ADD COLUMN `spy_score` INT NULL DEFAULT 0 AFTER `inspire_score`,
ADD COLUMN `attack_item_score` INT NULL DEFAULT 0 AFTER `spy_score`,
ADD COLUMN `attack_break_item_score` INT NULL DEFAULT 0 AFTER `attack_item_score`,
ADD COLUMN `kill_score` INT NULL DEFAULT 0 AFTER `attack_break_item_score`;

ALTER TABLE `user_dungeon_explorer_army`
ADD COLUMN `is_have_zombie_soldier` INT(11) NULL DEFAULT 0 AFTER `titan_battle_info`;

ALTER TABLE `user_dungeon_explorer_act`
ADD COLUMN `attack_zombie_monster_score` INT(11) NULL DEFAULT 0 AFTER `is_send_un_used_item`,
ADD COLUMN `attack_zombie_monster_max_score` INT(11) NULL DEFAULT 0 AFTER `attack_zombie_monster_score`,
ADD COLUMN `attack_zombie_monster_score_update_time_int` INT(11) NULL DEFAULT 0 AFTER `attack_zombie_monster_max_score`,
ADD COLUMN `attack_zombie_monster_max_score_update_time_int` INT(11) NULL DEFAULT 0 AFTER `attack_zombie_monster_score_update_time_int`;

ALTER TABLE `kingdom_war` 
ADD COLUMN `send_reward` TINYINT(4) NULL DEFAULT '0' AFTER `cross_war_id`;

CREATE TABLE `mail_payment_duplicate` (
   `id` bigint(20) NOT NULL,
   `user_id` bigint(20) NOT NULL,
   `sender` bigint(20) NOT NULL,
   `receiver` bigint(20) NOT NULL,
   `mail_type` int(5) NOT NULL,
   `title` bigint(20) DEFAULT '0',
   `content` bigint(20) DEFAULT '0',
   `reward` varchar(1000) DEFAULT NULL,
   `send_time` int(10) DEFAULT '0',
   `coin` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id_normal` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
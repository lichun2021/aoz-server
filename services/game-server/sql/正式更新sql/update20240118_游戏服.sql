ALTER TABLE `automatic_kill_monster_log`
  ADD COLUMN `ext_log` VARCHAR(200) NULL AFTER `ext_state`; 

CREATE TABLE `user_web_payment_lottery_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `current_purchase_score` int(11) DEFAULT NULL,
  `current_draw_score` int(11) DEFAULT NULL,
  `current_draw_count` int(11) DEFAULT NULL,
  `jack_pot_tag` tinyint(4) DEFAULT NULL,
  `jack_pot_count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_web_payment_lottery_record` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `draw_count` int(11) DEFAULT NULL,
  `draw_rewards` varchar(1000) DEFAULT NULL,
  `jack_pot_tag` tinyint(4) DEFAULT NULL,
  `luck_point` int(11) DEFAULT NULL,
  `draw_timestamp` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
CREATE TABLE `alliance_boss_global_state_temp` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  `reward_time` bigint(20) DEFAULT NULL,
  `send_reward` tinyint(4) DEFAULT NULL,
  `has_send_unopen_mail` tinyint(3) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uuu` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
INSERT INTO `alliance_boss_global_state_temp` (`start_time`, `end_time`, `reward_time`, `send_reward`, `has_send_unopen_mail`) values('1590364800000', '1590948000000', '1590969600000', '0', '0');
insert into alliance_boss_global_state(`start_time`, `end_time`, `reward_time`, `send_reward`, `has_send_unopen_mail`) select `start_time`, `end_time`, `reward_time`, `send_reward`, `has_send_unopen_mail` from alliance_boss_global_state_temp  where not exists (select start_time from alliance_boss_global_state where start_time >= 1590364800000) and exists (select start_time from alliance_boss_global_state) limit 1;


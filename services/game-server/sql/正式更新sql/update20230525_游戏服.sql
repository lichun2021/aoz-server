ALTER TABLE `user_pop_panel_suit_activity` ADD COLUMN `pop_time` BIGINT(20) NULL COMMENT '弹板弹出时间' AFTER `suit_parts`; 

alter table royal_war_first_join
    add stage_reward4 tinyint null,
    add stage_reward5 tinyint null,
    add stage_reward6 tinyint null,
    add stage_reward7 tinyint null,
    add stage_reward8 tinyint null,
    add stage_reward9 tinyint null,
    add map_super_user_end_time int null;

CREATE TABLE `alliance_carnival_building` (
  `alliance_id` bigint(20) NOT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT '0',
  `node_id` int(11) DEFAULT '0',
  `demolished` tinyint(4) DEFAULT '0',
  `battle_id` bigint(20) DEFAULT '0',
  `last_attacker` bigint(20) NOT NULL DEFAULT '0',
  `expired_time` INT(11) NOT NULL DEFAULT 0,
  `score` INT(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`alliance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `super_cycle_war_batch_operation` 
ADD COLUMN `carnival_rob_score` BIGINT(20) NULL DEFAULT '0' ,
ADD COLUMN `carnival_lost_score` BIGINT(20) NULL DEFAULT '0';

ALTER TABLE `alliance`
ADD COLUMN super_carnival_seize_hall_attack_clock int(11) DEFAULT -1 NULL COMMENT '激战争夺殿进攻时间点';

CREATE TABLE `user_expire_notification_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `achieve_info` varchar(500) DEFAULT NULL,
  `times_info` varchar(500) DEFAULT NULL,
  `count_info` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
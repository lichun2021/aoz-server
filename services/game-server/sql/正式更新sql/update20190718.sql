ALTER TABLE `hero_info`
ADD COLUMN `active_skill_id` bigint(20) DEFAULT '0' AFTER `xp`;

ALTER TABLE `hero_officer`
ADD COLUMN `hero_fight4` int(11) DEFAULT '0' AFTER `hero_fight3`,
ADD COLUMN `hero_fight5` int(11) DEFAULT '0' AFTER `hero_fight4`;

CREATE TABLE `hero_active_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `state` int(11) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `finish_time` int(11) DEFAULT '0',
  `can_use_time` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_td_endless` (
  `user_id` bigint(20) NOT NULL,
  `fight_count` int(11) DEFAULT NULL,
  `refresh_time` int(11) DEFAULT NULL,
  `max_score` int(11) DEFAULT NULL,
  `last_wave` int(11) DEFAULT '0',
  `secret_key` varchar(100) DEFAULT NULL,
  `hp` int(11) DEFAULT NULL,
  `money` int(11) DEFAULT NULL,
  `current_score` int(11) DEFAULT NULL,
  `tower_data` varchar(2000) DEFAULT NULL,
  `item_data` varchar(1000) DEFAULT NULL,
  `selected_item_data` varchar(1000) DEFAULT NULL,
  `rewards` varchar(1000) DEFAULT NULL,
  `refresh_rewards` varchar(1000) DEFAULT NULL,
  `refresh_count` int(11) DEFAULT NULL,
  `wave_monsters` varchar(1000) DEFAULT NULL,
  `wave_entrance` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

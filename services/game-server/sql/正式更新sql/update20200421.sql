CREATE TABLE `user_feed_box_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `level` int(11) DEFAULT '0',
  `xp` int(11) DEFAULT '0',
  `unlock_mojo_level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_battle_stat` 
CHANGE COLUMN `kill_count` `kill_count` BIGINT(20) UNSIGNED NOT NULL default 0 ; 

delete from battle_report;
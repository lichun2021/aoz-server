
CREATE TABLE `user_web_payment_pack_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `enter_time` bigint(20) DEFAULT NULL,
  `buy_count` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `hero_info` ADD skin_gid INT(11) DEFAULT 0 NOT NULL AFTER active_skill_id;

CREATE TABLE `hero_skin_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `hero_skin_gid` int(11) DEFAULT NULL,
  `hero_gid` int(11) DEFAULT NULL,
  `rank` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE user_web_payment_lottery_activity DROP COLUMN jack_pot_tag;
ALTER TABLE user_web_payment_lottery_activity DROP COLUMN jack_pot_count;
ALTER TABLE user_web_payment_lottery_activity ADD draw_count varchar(1000) NULL;
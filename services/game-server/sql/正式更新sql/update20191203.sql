ALTER TABLE `user_push_callback` ADD COLUMN `push_reward_day` int(11) DEFAULT '0' AFTER `push_day`;
ALTER TABLE `user_push_callback` ADD COLUMN `comeback_state` int(11) DEFAULT '0' AFTER `push_reward_day`;
ALTER TABLE `user_push_callback` ADD COLUMN `comeback_city_level` int(11) DEFAULT '0' AFTER `comeback_state`;

CREATE TABLE `user_push_callback_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `loss_day` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `reward_state` int(11) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_incity_td_log` ADD COLUMN `city_level` int(11) DEFAULT '0' AFTER `cur_level`;
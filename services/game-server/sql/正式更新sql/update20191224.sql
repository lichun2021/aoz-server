CREATE TABLE `user_endless_ordnance_shop` (
  `user_id` bigint(20) NOT NULL,
  `shop_items` varchar(255) NOT NULL DEFAULT '',
  `shop_item_nums` varchar(255) NOT NULL,
  `item_discount` varchar(255) NOT NULL DEFAULT '',
  `user_buy_items` varchar(1000) NOT NULL DEFAULT '',
  `refresh_index` int(11) NOT NULL DEFAULT '0',
  `last_reset_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_endless_ordnance_refresh_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `cost` int(11) DEFAULT NULL,
  `refresh_index` int(11) DEFAULT NULL,
  `refresh_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_endless_ordnance_buy_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `cost` int(11) DEFAULT NULL,
  `item_id` int(11) DEFAULT NULL,
  `buy_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_td_endless` 
ADD COLUMN `born_item_data` varchar(1000) DEFAULT NULL AFTER `weekrank_reward`;

ALTER TABLE `user_td_endless` 
ADD COLUMN `selected_born_item_data` varchar(1000) DEFAULT NULL AFTER `born_item_data`;

CREATE TABLE `gs_ban_user` (
  `user_id` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_christmas_gift_activity` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `last_gift_interval_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

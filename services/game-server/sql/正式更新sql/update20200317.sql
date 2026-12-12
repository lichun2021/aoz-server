CREATE TABLE `decorate_chris_tree_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT 0,
  `act_id` bigint(20) DEFAULT 0,
  `score` int(11) DEFAULT 0,
  `cur_score` int(11) DEFAULT 0,
  `have_buy_shop` varchar(1000) DEFAULT '',
  `ref_shop_time` int(11) DEFAULT 0,
  `have_buy_ex_shop` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_chris_tree_alli` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alli_id` bigint(20) DEFAULT NULL,
  `act_id` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `alli_act` (`alli_id`,`act_id`),
  KEY `act_id` (`act_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `activity_decorate_chris_state` (
  `activity_id` bigint(20) NOT NULL,
  `start_time` int(11) DEFAULT NULL,
  `finish_time` int(11) DEFAULT NULL,
  `send_mail_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`activity_id`),
  KEY `send_mail_time` (`send_mail_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_chris_tree_user_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `act_id` bigint(20) DEFAULT NULL,
  `start_time` int(11) DEFAULT 0,
  `score` int(11) DEFAULT 0,
  `use_type` int(11) DEFAULT 0,
  `cost_reward` varchar(1000) DEFAULT '',
  `reward` varchar(1000) DEFAULT '',
  `random_reward` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `act_id` (`act_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_alliance_upgrade_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `operate_time` bigint(20) NOT NULL DEFAULT '0',
  `allianc_id` bigint(20) NOT NULL DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `allianc_id` (`allianc_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
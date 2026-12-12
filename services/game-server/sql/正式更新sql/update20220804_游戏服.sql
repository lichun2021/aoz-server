CREATE TABLE `mail_three_kingdom` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `alli_id` bigint(20) DEFAULT '0',
  `alli_str` varchar(1000) DEFAULT NULL,
  `notice_type` int(5) DEFAULT '0',
  `rank` int(5) DEFAULT '0',
  `name` varchar(1000) DEFAULT NULL,
  `alli_name` varchar(1000) DEFAULT NULL,
  `a_list` longtext,
  `score1` int(11) DEFAULT '0',
  `att_count1` int(11) DEFAULT '0',
  `lost_power1` bigint(20) DEFAULT '0',
  `power1` bigint(20) DEFAULT '0',
  `score2` int(11) DEFAULT '0',
  `att_count2` int(11) DEFAULT '0',
  `lost_power2` bigint(20) DEFAULT '0',
  `power2` bigint(20) DEFAULT '0',
  `ext` varchar(4000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_unique` (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `three_kingdom_inspire_user` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `act_id` bigint(20) DEFAULT NULL,
   `alli_id` bigint(20) DEFAULT NULL,
   `count` int(11) DEFAULT NULL COMMENT '当前布阵阶段增幅次数',
   `total` int(11) DEFAULT NULL COMMENT '总消耗',
   `last_time` bigint(20) DEFAULT '0' COMMENT '上一次操作的时间，用于刷新count和destroy_count',
   `destroy_count` int(11) DEFAULT '0' COMMENT '当前布阵阶段破坏锤数量',
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act_alli` (`act_id`,`alli_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
 
CREATE TABLE `three_kingdom_war_item` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT NULL,
   `count` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;


 CREATE TABLE `three_kingdom_war_shop` (
  `user_id` bigint(20) NOT NULL,
  `shop_items` varchar(50) NOT NULL,
  `refresh_count` int(11) DEFAULT '0',
  `last_refresh_time` int(11) DEFAULT '0',
  `coin` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `tk_war_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `gid` int(11) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `count` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `tk_war_user_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `score` int(11) NOT NULL DEFAULT '0',
  `status` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `mail_pvp` 
ADD COLUMN `tk_war_id` BIGINT(20) NULL DEFAULT '0',
ADD COLUMN `tk_war_name` VARCHAR(50) NULL DEFAULT NULL ;

CREATE TABLE `operate_tk_war_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `uid` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `act_status` int(11) DEFAULT '0',
  `score` int(11) DEFAULT '0',
  `alliance_score` int(11) DEFAULT '0',
  `hunt_treasure_coin` int(11) DEFAULT '0',
  `payment_coin` int(11) DEFAULT '0',
  `inspire_coin` int(11) DEFAULT '0',
  `item_buy_coin` int(11) DEFAULT '0',
  `shop_refresh_coin` int(11) DEFAULT '0',
  `attack_item` int(11) DEFAULT '0',
  `defend_item` int(11) DEFAULT '0',
  `compose_item` int(11) DEFAULT '0',
  `defend_item_score` int(11) DEFAULT '0',
  `inspire_score` int(11) DEFAULT '0',
  `spy_score` int(11) DEFAULT '0',
  `attack_item_score` int(11) DEFAULT '0',
  `attack_break_item_score` int(11) DEFAULT '0',
  `kill_score` int(11) DEFAULT '0',
  `buy_lucky_coin` int(11) DEFAULT '0',
  `refresh_lucky_coin` int(11) DEFAULT '0',
  `buy_gold_coin` int(11) DEFAULT '0',
  `refresh_gold_coin` int(11) DEFAULT '0',
  `break_num` int(11) DEFAULT '0',
  `be_break_num` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `uid` (`uid`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `three_kingdom_hunt_treasure_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_id` bigint(20) NOT NULL,
  `item_datas` varchar(4096) NOT NULL DEFAULT '',
  `exchange_datas` varchar(4096) NOT NULL DEFAULT '',
  `exchange_num` int(11) NOT NULL DEFAULT '0',
  `is_open` int(11) NOT NULL DEFAULT '0',
  `key_num` int(11) NOT NULL DEFAULT '0',
  `buied_num` int(11) DEFAULT '0',
  `is_send_all` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_act` (`user_id`,`act_id`),
  KEY `act` (`act_id`)
) ENGINE=InnoDB AUTO_INCREMENT=325 DEFAULT CHARSET=utf8;

CREATE TABLE `decorate_dock` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT '0',
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
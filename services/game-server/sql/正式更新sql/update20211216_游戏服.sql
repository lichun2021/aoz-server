CREATE TABLE `valley_war_item` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `gid` int(11) DEFAULT NULL,
   `level` int(11) DEFAULT NULL,
   `count` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_shop` (
   `user_id` bigint(20) NOT NULL,
   `shop_items` varchar(50) NOT NULL,
   `refresh_count` int(11) DEFAULT '0',
   `last_refresh_time` int(11) DEFAULT '0',
   PRIMARY KEY (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_inspire_user` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `act_id` bigint(20) DEFAULT NULL,
   `alli_id` bigint(20) DEFAULT NULL,
   `count` int(11) DEFAULT NULL,
   `total` int(11) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act_alli` (`act_id`,`alli_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
 
 
 
 ALTER TABLE `mail_pvp` ADD COLUMN `valley_war_id` bigint(20) DEFAULT '0';
 ALTER TABLE `mail_pvp` ADD COLUMN `valley_war_name` varchar(50) DEFAULT NULL;
 
 
CREATE TABLE `mail_valley_war` (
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



CREATE TABLE `operate_valley_item_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20)  DEFAULT '0',
  `uid` bigint(20) DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0' ,
  `city_level` int(11) DEFAULT '0',
  `name` varchar(1000) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0' ,
  `count` int(11) DEFAULT '0' ,
  `current_pay` float DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_valley_item_use_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20)  DEFAULT '0',
  `uid` bigint(20) DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `last_time` int(11) DEFAULT '0' ,
  `city_level` int(11) DEFAULT '0',
  `name` varchar(1000) DEFAULT NULL,
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0' ,
  `count` int(11) DEFAULT '0' ,
  `current_pay` float DEFAULT '0',
  `ftype` varchar(1000) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT '0' ,
  `node_id` int(11) DEFAULT '0' ,
  `target_user_id` bigint(20) DEFAULT '0' ,
  `target_user_name` varchar(1000) DEFAULT '0' ,
  `target_user_city_lv` int(11) DEFAULT '0' ,
  PRIMARY KEY (`id`),
  KEY `uid` (`uid`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `target_user_id` (`target_user_id`) USING BTREE,
  KEY `date_id` (`date_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `valley_war_donate_user` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL,
   `act_id` bigint(20) NOT NULL,
   `point` int(11) NOT NULL DEFAULT '0',
   `status` varchar(45) DEFAULT NULL,
   `counts` varchar(45) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act` (`act_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `alliance_building`
ADD COLUMN `expired_time` INT(11) NOT NULL DEFAULT 0 AFTER `in_alliance_boss`;

CREATE TABLE `valley_war_user_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL,
   `act_id` bigint(20) NOT NULL,
   `score` int(11) NOT NULL DEFAULT '0',
   `status` varchar(45) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `user_act` (`user_id`,`act_id`),
   KEY `act` (`act_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `operate_valley_war_log` (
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
   `donate_coin` int(11) DEFAULT '0',
   `payment_coin` int(11) DEFAULT '0',
   `inspire_coin` int(11) DEFAULT '0',
   `item_buy_coin` int(11) DEFAULT '0',
   `shop_refresh_coin` int(11) DEFAULT '0',
   `attack_item` int(11) DEFAULT '0',
   `defend_item` int(11) DEFAULT '0',
   `compose_item` int(11) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE,
   KEY `uid` (`uid`) USING BTREE,
   KEY `date_id` (`date_id`) USING BTREE,
   KEY `activity_id` (`activity_id`) USING BTREE
 ) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext` 
ADD COLUMN `badge_guide` TINYINT(4) NOT NULL DEFAULT 0 AFTER `uraniumcard_popup`;

CREATE TABLE `mail_alliance_honour_building` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `duration` int(10) DEFAULT '0',
  `text_type` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
CREATE TABLE `alliance_reparation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `create_time` bigint(20) DEFAULT NULL,
  `state` int(11) DEFAULT '0',
  `city_level` int(11) DEFAULT NULL,
  `helpers` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `userId` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mail_user_reparation` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `attacker_name` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext` 
ADD COLUMN `payment_sum` FLOAT NULL AFTER `client_power`;

update user_info_ext e,   (select sum(currency_ammount) as sumammount, user_id from payment_record group by user_id) t
set e.payment_sum = t.sumammount
where t.user_id=e.id;


CREATE TABLE `user_incity_td_info` (
  `user_id` bigint(20) NOT NULL,
  `count` int(11) NOT NULL DEFAULT '0',
  `next_start_time` int(11) NOT NULL DEFAULT '0',
  `secret_key` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_td_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `point` int(11) DEFAULT '0',
  `log_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext` 
ADD COLUMN `skin_remind` TINYINT NULL DEFAULT 0 AFTER `payment_sum`;

ALTER TABLE `alliance_chat` ADD COLUMN `city_war_point`  int(11) NULL DEFAULT '-1' AFTER `gif`;
ALTER TABLE `topic_info` ADD COLUMN `city_war_point`  int(11) NULL DEFAULT '-1' AFTER `hero_star`;

ALTER TABLE `mail_alliance_invite` 
ADD INDEX `alliance` (`alliance_id` ASC, `receiver` ASC);
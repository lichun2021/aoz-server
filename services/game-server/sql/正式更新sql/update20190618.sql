CREATE TABLE `user_lottery10_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `refresh_time` bigint(20) DEFAULT '0',
  `refresh_num` int(10) DEFAULT '0',
  `conf_id` int(10) DEFAULT '0',
  `lottery_num` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tower_defence` (
  `user_id` bigint(20) NOT NULL,
  `last_level` int(11) DEFAULT '0',
  `secret_key` varchar(100) DEFAULT NULL,
  `last_fight_time` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tower_defence_level` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `star` int(11) DEFAULT '0',
  `reward_star` int(11) DEFAULT '0',
  `min_pass_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user` (`user_id`,`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_tower_defence_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `level` int(11) DEFAULT NULL,
  `star` int(11) DEFAULT '0',
  `pass_time` int(11) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `win` tinyint(4) DEFAULT NULL,
  `summary` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `cycle_group_act_rank_board` 
CHANGE COLUMN `score` `score` BIGINT NULL DEFAULT '0' ;

CREATE TABLE `user_survey_ans_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `quest_id` int(11) DEFAULT '0',
  `answer_id` int(11) DEFAULT '0',
  `answer_str` text,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

CREATE TABLE `user_survey_que_act` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `enter_time` bigint(20) DEFAULT '0',
  `quest_id` int(11) DEFAULT '0',
  `reward_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

ALTER TABLE `activity_auction_item`
ADD COLUMN `reward` varchar(1000) DEFAULT NULL;

ALTER TABLE `user_tower_defence` 
ADD COLUMN `last_view_time` INT(11) NULL AFTER `last_fight_time`,
ADD COLUMN `need_remind` TINYINT NULL AFTER `last_view_time`;

ALTER TABLE `user_slaughter_carnival_activity` 
CHANGE COLUMN `attack_record` `attack_record` LONGTEXT NULL DEFAULT NULL ;

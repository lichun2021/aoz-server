CREATE TABLE `alliance_agenda` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `modify_time` int(11) DEFAULT '0',
  `expire_time` int(11) DEFAULT '0',
  `title` varchar(100) DEFAULT NULL,
  `content` varchar(1000) DEFAULT NULL,
  `need_offline_message` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `alliance_member` 
ADD COLUMN `last_view_agenda_time` INT(11) NULL DEFAULT 0 AFTER `officer`;

ALTER TABLE `alliance_agenda` ADD INDEX `expire_time` (`expire_time` DESC);

ALTER TABLE `alliance_agenda` 
ADD COLUMN `send_offline_message` TINYINT(4) NULL DEFAULT 0 AFTER `need_offline_message`;

ALTER TABLE `user_lucky_draw_activity` 
ADD COLUMN `remind_mail` TINYINT NULL DEFAULT 0 AFTER `total_normal_count`;


CREATE TABLE `user_accumulate_payment_item_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `activity_id` bigint(20) unsigned NOT NULL,
  `enter_time` bigint(20) unsigned NOT NULL,
  `total_mojo` int(11) DEFAULT NULL,
  `total_reward` int(11) DEFAULT NULL,
  `take_reward` int(11) DEFAULT NULL,
  `send_reward_mail` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_activity` (`user_id`,`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `mail_accumulate_payment_item_reward` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `activity_id` bigint(20) unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `user_accumulate_payment_item_act` 
ADD COLUMN `send_mail_time` INT(11) NULL AFTER `send_reward_mail`;

ALTER TABLE `broadcast_mail` 
ADD COLUMN `ext_data` VARCHAR(3000) NULL AFTER `sub_channel`;

ALTER TABLE `alliance_agenda` 
CHANGE COLUMN `title` `title` VARCHAR(100) CHARACTER SET 'utf8mb4' NULL DEFAULT NULL ,
CHANGE COLUMN `content` `content` VARCHAR(1000) CHARACTER SET 'utf8mb4' NULL DEFAULT NULL ;


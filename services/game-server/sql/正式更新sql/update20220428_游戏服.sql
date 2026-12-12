ALTER TABLE `group_purchasing_user_score` 
ADD COLUMN `alli_like` INT NULL DEFAULT 0 AFTER `alli_noti`;

ALTER TABLE `group_purchasing_user_score` 
ADD INDEX `act_alli` USING BTREE (`act_id`, `alliance_id`, `score`);

CREATE TABLE `group_purchasing_alliance_like` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `alli_user_id` bigint(20) DEFAULT NULL,
   `like_time` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `group_purchasing_user_score` 
ADD COLUMN `svr_like` INT NULL DEFAULT 0 AFTER `alli_like`;

ALTER TABLE `group_purchasing_user_score` 
ADD INDEX `act_score` (`act_id` ASC, `score` ASC);

CREATE TABLE `group_purchasing_server_like` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `svr_user_id` bigint(20) DEFAULT NULL,
   `like_time` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `group_purchasing_user_score` 
ADD COLUMN `refresh_time` BIGINT NULL DEFAULT 0 AFTER `svr_like`;

ALTER TABLE `mail_group_purchasing` 
ADD COLUMN `buff_gid` INT NULL DEFAULT 0 AFTER `content_text`;

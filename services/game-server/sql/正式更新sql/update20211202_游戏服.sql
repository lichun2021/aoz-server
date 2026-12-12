ALTER TABLE `topic_info` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0;

ALTER TABLE `topic_comment_text` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0 AFTER `gif`;

ALTER TABLE `alliance_chat` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0;

ALTER TABLE `mail_single_chat` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0;

ALTER TABLE `mail_group_chat` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0;

ALTER TABLE `mail_group_chat_audit` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0;

ALTER TABLE `mail_single_chat_audit` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0;

CREATE TABLE `user_novice_guidance_status_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `act_type` int(20) NOT NULL,
  `status` int(11) DEFAULT '0',
  `update_time_int` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
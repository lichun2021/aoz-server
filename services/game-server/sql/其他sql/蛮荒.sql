ALTER TABLE `mail_pvp` 
ADD COLUMN `legend_server` int(10) DEFAULT '0' AFTER `zombie_hospital_users`,
ADD COLUMN `legend_war_id` bigint(20) DEFAULT '0' AFTER `legend_server`,
ADD COLUMN `legend_report_id` bigint(20) DEFAULT '0' AFTER `legend_war_id`,
ADD COLUMN `legend_battle_server` int(10) DEFAULT '0' AFTER `legend_report_id`,
ADD COLUMN `legend_tip` tinyint(1) DEFAULT '0' AFTER `legend_battle_server`;



CREATE TABLE `operate_mail_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `cate` int(11) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `mail_id` bigint(20) DEFAULT '0',
  `mail_type` int(11) DEFAULT '0',
  `reward` varchar(2000) DEFAULT NULL,
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `mail_id` (`mail_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


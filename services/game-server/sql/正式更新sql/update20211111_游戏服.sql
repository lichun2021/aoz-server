alter table `operate_troop_log`
add column `dead12` bigint default 0 after `dead11`,
add column `dead13` bigint default 0 after `dead12`,
add column `wound12` bigint default 0 after `wound11`,
add column `wound13` bigint default 0 after `wound12`,
ALGORITHM=INPLACE, LOCK=NONE;

CREATE TABLE `mail_welfare` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_world_mission_rewarded` (
	`id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `gid` bigint DEFAULT 0,
    `target_1_rewarded` tinyint DEFAULT 0,
    `target_2_rewarded` tinyint DEFAULT 0,
    `target_3_rewarded` tinyint DEFAULT 0,
    `target_4_rewarded` tinyint DEFAULT 0,
    `target_5_rewarded` tinyint DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
 
 ALTER TABLE `mail_world_mission_finished`
 ADD COLUMN `target` double DEFAULT 0;

delete from system_conf where `name` = 'world_mission_new_logic';
INSERT INTO `system_conf` (`name`,int_value1) VALUES ('world_mission_new_logic', UNIX_TIMESTAMP());
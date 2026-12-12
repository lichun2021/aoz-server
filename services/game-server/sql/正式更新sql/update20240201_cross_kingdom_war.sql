CREATE TABLE `unrivaled_monthly_user` (
  `id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `language` int(10) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `sys_icon` bigint(20) NOT NULL DEFAULT '0',
  `cus_icon` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `kingdom_member_gid` int(10) NOT NULL DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `alliance_name` varchar(1000) DEFAULT NULL,
  `alliance_short_name` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `unrivaled_monthly_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `group_id` int(10) DEFAULT NULL,
  `rank_score` int(11) DEFAULT NULL,
  `hero1_gid` int(11) DEFAULT NULL,
  `hero1_skin_gid` int(11) DEFAULT NULL,
  `hero2_gid` int(11) DEFAULT NULL,
  `hero2_skin_gid` int(11) DEFAULT NULL,
  `hero3_gid` int(11) DEFAULT NULL,
  `hero3_skin_gid` int(11) DEFAULT NULL,
  `hero4_gid` int(11) DEFAULT NULL,
  `hero4_skin_gid` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `activity_group` (`activity_id`, `group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `unrivaled_monthly_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(10) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `group_id` int(10) NOT NULL DEFAULT '0',
  `rank_reward` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `server` (`server_id`) USING BTREE,
  KEY `activity` (`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
CREATE TABLE `cross_alli_bounty` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动id',
  `server_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器id',
  `server_group_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '服务器匹配后的组id',
  `match_group_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '联盟匹配后的组id',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '联盟id',
  `power` bigint(20) NOT NULL DEFAULT '0' COMMENT '活动开始时的联盟战力',
  `bounty` bigint(20) NOT NULL DEFAULT '0' COMMENT '联盟赏金',
  `last_update_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '最近一次更新排名的时间戳，单位毫秒',
  PRIMARY KEY (`id`),
  UNIQUE KEY `alliance_activity` (`alliance_id`,`activity_id`) USING BTREE,
  KEY `match_group_id` (`match_group_id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8 COMMENT='联盟赏金活动, 联盟匹配';


CREATE TABLE `cross_alli_bounty_server` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
	`server_group` varchar(100) NOT NULL DEFAULT '' COMMENT '分组后处于同一组的服务器id，逗号分隔',
	PRIMARY KEY (`id`),
	KEY `activity_server`(`activity_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '联盟赏金活动, 服务器匹配';

CREATE TABLE `cross_alli_bounty_match` (
	`id` bigint NOT NULL AUTO_INCREMENT,
	`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
	`server_group_id` bigint NOT NULL DEFAULT '0' COMMENT '服务器匹配后的组id',
	`alli_group` varchar(100) NOT NULL DEFAULT '' COMMENT '分组后处于同一组的联盟id，逗号分隔',
	`alli_power` varchar(100) NOT NULL DEFAULT '' COMMENT '分组后处于同一组的联盟的战力，逗号分隔',
	PRIMARY KEY (`id`),
	KEY `activity_server`(`activity_id`, `server_group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT = '联盟赏金活动, 联盟匹配';

ALTER TABLE `legend_user_info`
Add COLUMN `queen` int(11) NOT NULL DEFAULT '0';

ALTER TABLE `expedition_user_info`
Add COLUMN `queen` int(11) NOT NULL DEFAULT '0';
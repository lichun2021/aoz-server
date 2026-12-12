ALTER TABLE `user_switch`
ADD COLUMN `is_client_open_push` tinyint(4) NULL DEFAULT 0 COMMENT '客户端打开推送功能，1为允许推送状态，0：关闭，默认关闭状态' AFTER `assistant_list`;

CREATE TABLE `forbid_war_chat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `war_type` int(11) DEFAULT NULL,
  `war_status` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=191 DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext` 
ADD COLUMN `expedition_war_id` bigint(20) DEFAULT '0' comment '远征warid' AFTER `legend_war_y` ,
ADD COLUMN `expedition_war_x` int(10) DEFAULT '0' comment '远征坐标x' AFTER `expedition_war_id` ,
ADD COLUMN `expedition_war_y` int(10) DEFAULT '0'  comment '远征坐标y' AFTER `expedition_war_x`,
ADD COLUMN `init_expedition_war` tinyint(1) DEFAULT '0'  comment '第一次开启远征是否发送过邮件' AFTER `expedition_war_y`;

CREATE TABLE `mail_expedition_war` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `war_cate` int(11) NOT NULL DEFAULT '0' comment '远征邮件不同类型',
  `war_type` int(11) NOT NULL DEFAULT '0' comment '初赛决赛半决赛',
  `war_id` bigint(20) NOT NULL DEFAULT '0' comment 'warid',
  `season_idx` bigint(20) NOT NULL DEFAULT '0' comment '赛季',
  `loop_idx` bigint(20) NOT NULL DEFAULT '0' comment '第几轮',
  `battle_idx` bigint(20) NOT NULL DEFAULT '0' comment '第几场战斗',
  `value1` varchar(2000) DEFAULT NULL comment '不同类型远征邮件描述',
  `value2` varchar(2000) DEFAULT NULL comment '不同类型远征邮件描述',
  `value3` varchar(2000) DEFAULT NULL comment '不同类型远征邮件描述',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `kingdom_info_expedition` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `king_id` bigint(20) NOT NULL comment '国王id',
  `king_time` int(11) DEFAULT '0' comment '国王任命时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_retention_info` (
  `user_id` bigint(20) NOT NULL,
  `day1` tinyint(4) DEFAULT '0' comment '次日登录标识是否发给客户端',
  `day7` tinyint(4) DEFAULT '0' comment '7日登录标识是否发给客户端',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='玩家留存标志位';

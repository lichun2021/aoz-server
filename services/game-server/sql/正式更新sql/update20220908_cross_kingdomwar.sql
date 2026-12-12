CREATE TABLE `build_act` (
  `act_id` bigint(20) NOT NULL DEFAULT '0',
  `start_time` bigint(20) DEFAULT NULL,
  `end_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`act_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_server` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `personal_rank_reward` tinyint(4) DEFAULT '0',
  `task_reward` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `act_server` (`activity_id`,`server_id`) USING BTREE,
  KEY `server` (`server_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_building` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `floor` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `act` (`act_id`,`group_id`,`floor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_user_info` (
  `id` bigint(20) NOT NULL DEFAULT '0',
  `name` varchar(50) DEFAULT NULL,
  `sys_icon` bigint(20) DEFAULT NULL,
  `cus_icon` bigint(20) DEFAULT NULL,
  `server_id` int(11) DEFAULT NULL,
  `icon_box` int(11) DEFAULT NULL,
  `alliance_name` varchar(50) DEFAULT NULL,
  `alliance_short_name` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_user_score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `score` int(11) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `refresh_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `act_user` (`user_id`,`act_id`),
  KEY `act` (`act_id`,`group_id`,`score`,`refresh_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `build_act_building_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) DEFAULT NULL,
  `group_id` int(11) DEFAULT NULL,
  `start_floor` int(11) DEFAULT NULL,
  `end_floor` int(11) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `act_group` (`act_id`,`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `catch_fish_cross_user_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `act_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `group_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器分组',
  `server_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器ID',
  `user_name` varchar(200) DEFAULT NULL,
  `alliance_short_name` varchar(200) DEFAULT NULL,
  `alliance_name` varchar(200) DEFAULT NULL,
  `score` int(11) NOT NULL DEFAULT '0' COMMENT '积分',
  `update_time` bigint(20) DEFAULT '0' COMMENT '积分更新时间',
  `catch_fish_count` int(11) DEFAULT '0',
  `fish` varchar(2000) DEFAULT NULL COMMENT '捕到的鱼',
  `fish_steal` varchar(2000) DEFAULT NULL COMMENT '偷到的鱼',
  `icon` bigint(20) DEFAULT '1' COMMENT '系统头像',
  `custom_icon` bigint(20) DEFAULT '-1' COMMENT '自定义头像',
  `icon_box` int(11) DEFAULT '0' COMMENT '头像框',
  `stolen_times` int(11) DEFAULT '0' COMMENT '被偷鱼的次数',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `act_score` (`act_id`,`score`),
  KEY `act_rank` (`act_id`,`group_id`,`score`,`update_time`)
) ENGINE=InnoDB AUTO_INCREMENT=766 DEFAULT CHARSET=utf8;

CREATE TABLE `catch_fish_server_config` (
  `id`                  BIGINT(20)      NOT NULL AUTO_INCREMENT,
  `extranet_ip`         VARCHAR(1000)            DEFAULT NULL,
  `extranet_tcp_port`   INT(11)         NOT NULL DEFAULT '0',
  `extranet_http_port`  INT(11)         NOT NULL DEFAULT '0',
  `intranet_ip`         VARCHAR(1000)            DEFAULT NULL,
  `intranet_port`       INT(11)         NOT NULL DEFAULT '0',
  `status`              INT(11)         NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8;

CREATE TABLE `catch_fish_server` (
  `id`                  BIGINT(20)      NOT NULL AUTO_INCREMENT,
  `activity_id`         BIGINT(20)               DEFAULT NULL,
  `server_id`           INT(11)                  DEFAULT NULL,
  `rank_reward`         TINYINT(4)               DEFAULT '0'        COMMENT '排名奖励',
  `level_reward`        TINYINT(4)               DEFAULT '0'        COMMENT '补发等级奖励',
  `achieve_reward`      TINYINT(4)               DEFAULT '0'        COMMENT '补发成就奖励',
  PRIMARY KEY (`id`),
  UNIQUE KEY `act_server` (`activity_id`,`server_id`) USING BTREE,
  KEY `server` (`server_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;
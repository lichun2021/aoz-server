CREATE TABLE `cross_star_user_rank` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '玩家id',
  `user_name` varchar(1000) NOT NULL COMMENT '玩家名',
  `icon` bigint NOT NULL COMMENT '系统默认头像',
  `custom_icon` bigint NOT NULL COMMENT '自定义头像',
  `icon_box` int NOT NULL COMMENT '系统默认iconBox',
  `server_id` int NOT NULL DEFAULT '0' COMMENT '服务器id',
  `star_id` int NOT NULL DEFAULT '0' COMMENT '星球id',
  `score` bigint NOT NULL DEFAULT '0' COMMENT '分数',
  `alli_id` bigint DEFAULT '0' COMMENT '联盟id',
  `alli_name` varchar(1000) DEFAULT '' COMMENT '联盟名',
  `alli_short_name` varchar(1000) DEFAULT '' COMMENT '联盟简称',
  `rank_type` int NOT NULL COMMENT '排名类别',
  `user_power` int NOT NULL COMMENT '玩家战力',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `cross_star_alli_rank` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `alli_id` bigint NOT NULL DEFAULT '0' COMMENT '联盟id',
  `alli_name` varchar(1000) DEFAULT '' COMMENT '联盟名',
  `alli_short_name` varchar(1000) DEFAULT '' COMMENT '联盟简称',
  `flag` varchar(1000) NOT NULL COMMENT '联盟旗帜',
  `score` bigint NOT NULL DEFAULT '0' COMMENT '联盟战力',
  `server_id` int NOT NULL DEFAULT '0' COMMENT '服务器id',
  `star_id` int NOT NULL DEFAULT '0' COMMENT '星球id',
  `chief_name` varchar(1000) NOT NULL COMMENT '盟主名',
  `rank_type` int NOT NULL COMMENT '排名类别',
  PRIMARY KEY (`id`),
  KEY `alli_id` (`alli_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
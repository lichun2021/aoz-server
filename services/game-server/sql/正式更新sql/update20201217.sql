CREATE TABLE `dungeon_explorer_global_score`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) NULL DEFAULT NULL COMMENT '活动id',
  `group_id` int(11) NULL DEFAULT NULL COMMENT '分组id',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `server_id` bigint(20) NULL DEFAULT NULL COMMENT '服务器id',
  `score` bigint(20) NULL DEFAULT NULL COMMENT '零件数，排行分数',
  `alliance_id` bigint(20) NULL DEFAULT NULL COMMENT '玩家联盟id',
  `alliance_short_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '玩家联盟简称',
  `add_time` bigint(20) NULL DEFAULT NULL COMMENT '最后增长时间',
  `period` int(11) NULL DEFAULT NULL COMMENT '当前地牢期数',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_activity_period`(`user_id`, `activity_id`, `period`) USING BTREE,
  INDEX `score`(`period`, `group_id`, `score`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARACTER SET = utf8  COMMENT = '地牢跨服排行榜' ;


CREATE TABLE `zombie_pet_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(11) DEFAULT '0',
  `pet_gid` int(11) DEFAULT '0',
  `state` int(11) DEFAULT '0',
  `start_time` bigint(20) DEFAULT '0',
  `finish_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`gid`,`pet_gid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

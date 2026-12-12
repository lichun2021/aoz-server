CREATE TABLE `dungeon_explorer_attack_zombie_monster_global_score` (
       `id` bigint(20) NOT NULL AUTO_INCREMENT,
       `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
       `group_id` int(11) DEFAULT NULL COMMENT '分组id',
       `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
       `user_name` varchar(100) DEFAULT NULL COMMENT '用户名',
       `server_id` bigint(20) DEFAULT NULL COMMENT '服务器id',
       `score` bigint(20) DEFAULT NULL COMMENT '零件数，排行分数',
       `alliance_id` bigint(20) DEFAULT NULL COMMENT '玩家联盟id',
       `alliance_short_name` varchar(100) DEFAULT NULL COMMENT '玩家联盟简称',
       `add_time` bigint(20) DEFAULT NULL COMMENT '最后增长时间',
       `period` int(11) DEFAULT NULL COMMENT '当前地牢期数',
       PRIMARY KEY (`id`) USING BTREE,
       UNIQUE KEY `user_activity_period` (`user_id`,`activity_id`,`period`) USING BTREE,
       KEY `score` (`period`,`group_id`,`score`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='地牢跨服攻击丧尸怪分值排行榜';



CREATE TABLE `dungeon_explorer_attack_zombie_monster_max_global_score` (
       `id` bigint(20) NOT NULL AUTO_INCREMENT,
       `group_id` int(11) DEFAULT NULL COMMENT '分组id',
       `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
       `user_name` varchar(100) DEFAULT NULL COMMENT '用户名',
       `server_id` bigint(20) DEFAULT NULL COMMENT '服务器id',
       `score` bigint(20) DEFAULT NULL COMMENT '零件数，排行分数',
       `alliance_id` bigint(20) DEFAULT NULL COMMENT '玩家联盟id',
       `alliance_short_name` varchar(100) DEFAULT NULL COMMENT '玩家联盟简称',
       `add_time` bigint(20) DEFAULT NULL COMMENT '最后增长时间',
       PRIMARY KEY (`id`) USING BTREE,
       UNIQUE KEY `user_activity_period` (`user_id`,`group_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='地牢跨服最高分值排行榜';


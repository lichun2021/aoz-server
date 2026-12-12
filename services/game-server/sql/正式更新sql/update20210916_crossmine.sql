CREATE TABLE `team_racing_global_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   `team_id` bigint(20) DEFAULT '0' COMMENT '队伍Id',
   `member_num` int(11) DEFAULT '0' COMMENT '成员个数',
   `group_id` int(11) DEFAULT NULL COMMENT '分组id',
   `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
   `team_name` varchar(100) DEFAULT NULL COMMENT '队伍名',
   `server_id` bigint(20) DEFAULT NULL COMMENT '服务器id',
   `score` bigint(20) DEFAULT NULL COMMENT '零件数排行分数',
   `alliance_id` bigint(20) DEFAULT NULL COMMENT '玩家联盟id',
   `leader_name` varchar(255) DEFAULT NULL COMMENT '队长名字',
   `leader_icon` varchar(255) DEFAULT NULL COMMENT '队长头像',
   `member_data` varchar(4096) DEFAULT NULL COMMENT '队员数据',
   `add_time` bigint(20) DEFAULT NULL COMMENT '最后增长时间',
   `leader_alli_short_name` varchar(255) DEFAULT NULL COMMENT '队长的联名简称',
   PRIMARY KEY (`id`) USING BTREE,
   UNIQUE KEY `user_activity_` (`team_id`,`activity_id`,`group_id`) USING BTREE,
   KEY `score` (`activity_id`,`group_id`,`score`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='组队竞赛跨服排行榜'




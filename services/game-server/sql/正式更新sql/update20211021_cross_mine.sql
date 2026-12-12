CREATE TABLE `team_racing_broadcast_s` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
  `server_id` int(11) DEFAULT '0' COMMENT '服id',
  `value` varchar(40) DEFAULT '' COMMENT '玩家名字',
  `add_time` int(11) DEFAULT NULL COMMENT '生成时间',
  `group_id` int(11) DEFAULT NULL COMMENT '分组的Id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `act_id_idx` (`activity_id`,`group_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=386 DEFAULT CHARSET=utf8 COMMENT='组队竞赛跨服广播';
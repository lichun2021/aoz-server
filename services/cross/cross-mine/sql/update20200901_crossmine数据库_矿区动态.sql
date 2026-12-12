CREATE TABLE `cross_mine_news_feed` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `group_id` int(11) DEFAULT NULL COMMENT '对应分区的信息',
  `node_id` bigint(20) DEFAULT NULL COMMENT '战斗节点ID',
  `create_time` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `news_type` int(11) DEFAULT NULL COMMENT '类型，0表示掠夺，1表示占领',
  `attack_win` tinyint(4) DEFAULT NULL COMMENT '进攻是否成功',
  `attack_user_id` bigint(20) DEFAULT NULL COMMENT '进攻用户id',
  `attack_server_id` int(11) DEFAULT NULL COMMENT '进攻用户服务器id',
  `defence_user_id` bigint(20) DEFAULT NULL COMMENT '防守用户id',
  `defence_server_id` int(11) DEFAULT NULL COMMENT '防守用户服务器id',
  `attacker` varchar(10000) DEFAULT NULL COMMENT '进攻用户的各种信息，例如图标联盟等',
  `defender` varchar(10000) DEFAULT NULL COMMENT '防守用户的各种信息，例如图标联盟等',
  PRIMARY KEY (`id`),
  KEY `group_time` (`group_id`,`create_time` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

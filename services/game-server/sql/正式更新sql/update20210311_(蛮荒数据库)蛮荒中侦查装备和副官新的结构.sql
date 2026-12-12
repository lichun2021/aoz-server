ALTER TABLE `legend_war_node_city` 
ADD COLUMN `heros` text,
ADD COLUMN `equips` text,
ADD COLUMN `titans` text;

CREATE TABLE `expedition_war_titan` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `name` varchar(200) DEFAULT NULL COMMENT '泰坦名字',
  `gid` int(11) DEFAULT '0',
  `advance_level` int(11) DEFAULT '0' COMMENT '泰坦阶数',
  `troop_id` bigint(20) DEFAULT '0' COMMENT '泰坦是否出征 出征的时候值是部队id',
  `skills` varchar(200) DEFAULT NULL COMMENT '泰坦技能',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `expedition_war_node_city` 
ADD COLUMN `titans` text;

CREATE TABLE `legend_war_titan` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `name` varchar(200) DEFAULT NULL COMMENT '泰坦名字',
  `gid` int(11) DEFAULT '0',
  `advance_level` int(11) DEFAULT '0' COMMENT '泰坦阶数',
  `troop_id` bigint(20) DEFAULT '0' COMMENT '泰坦是否出征 出征的时候值是部队id',
  `skills` varchar(200) DEFAULT NULL COMMENT '泰坦技能',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
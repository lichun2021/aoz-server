create table `hero_super_attri` (
`id` bigint NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0',
`hero_gid` int NOT NULL DEFAULT '0' COMMENT '英雄的gid',
`attri_ids` varchar(200) NOT NULL DEFAULT '' COMMENT '当前每条属性在xml配置中的id',
`last_ids` varchar(200) NOT NULL DEFAULT '' COMMENT '上一次随机到的属性在xml配置中的id',
`attri_levels` varchar(100) NOT NULL DEFAULT '' COMMENT '每条属性对应的等级',
`attri_exps` varchar(100) NOT NULL DEFAULT '' COMMENT '每条属性目前的经验',
PRIMARY KEY(`id`),
KEY (`user_id`) USING BTREE
) DEFAULT CHARSET=utf8;

create table `hero_super_attri_reforge_log` (
`id` bigint NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0',
`hero_gid` int NOT NULL DEFAULT '0' COMMENT '英雄的gid',
`attri_ids` varchar(200) NOT NULL DEFAULT '' COMMENT '当前每条属性在xml配置中的id',
`attri_levels` varchar(200) NOT NULL DEFAULT '' COMMENT '每条属性对应的等级',
`lock_zero` int NOT NULL DEFAULT '0' COMMENT '锁住0条去重铸的次数',
`lock_one` int NOT NULL DEFAULT '0' COMMENT '锁住1条去重铸的次数',
`lock_two` int NOT NULL DEFAULT '0' COMMENT '锁住2条去重铸的次数',
`lock_three` int NOT NULL DEFAULT '0' COMMENT '锁住3条去重铸的次数',
`lock_four` int NOT NULL DEFAULT '0' COMMENT '锁住4条去重铸的次数',
`total_times` int NOT NULL DEFAULT '0' COMMENT '重铸的总次数',
`total_pieces` int NOT NULL DEFAULT '0' COMMENT '重铸的总消耗碎片数',
PRIMARY KEY(`id`),
KEY (`user_id`) USING BTREE
) DEFAULT CHARSET=utf8;

CREATE TABLE `mail_alliance_boss_finish_final_wave` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) unsigned NOT NULL,  
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `send_time` int(10) unsigned NOT NULL,  
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `alliance_name` varchar(500) DEFAULT '',
  `alliance_short_name` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

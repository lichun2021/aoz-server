ALTER TABLE `super_carnival_war` 
ADD COLUMN `seize_hall` TINYINT(4) NULL DEFAULT '0';


CREATE TABLE `super_carnival_war_rob_alli` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `war_id` bigint(20) NOT NULL DEFAULT '0',
   `server_id` int(10) NOT NULL DEFAULT '0',
   `alliance_id` bigint(20) NOT NULL DEFAULT '0',
   `rank` int(10) NOT NULL DEFAULT '0',
   `score` bigint(20) DEFAULT '0',
   `start_attack_time` bigint(20) DEFAULT '0',
   `alli_name` varchar(1000) DEFAULT '',
   PRIMARY KEY (`id`),
   KEY `war_id_normal` (`war_id`) USING BTREE,
   KEY `alliance_id_normal` (`alliance_id`) USING BTREE,
   KEY `server_id` (`server_id`) USING BTREE
 ) ENGINE=InnoDB  DEFAULT CHARSET=utf8;
 
 
 CREATE TABLE `super_carnival_war_rob_score_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0' COMMENT '服务器id',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '联盟id',
  `rank` int(10) DEFAULT '0' COMMENT '排行',
  `rob_score` bigint(20) DEFAULT '0' COMMENT '抢夺积分',
  `lost_score` bigint(20) DEFAULT '0' COMMENT '被抢积分',
  `battle_count` int(10) DEFAULT '0' COMMENT '激战争夺殿发生战斗次数',
  `battle_score` bigint(20) DEFAULT '0' COMMENT '激战争夺殿获得杀敌积分',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `alliance_id_normal` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='激战争夺殿记录';


ALTER TABLE `super_cycle_war_alli` 
ADD COLUMN `carnival_rob_score` BIGINT(20) NULL DEFAULT '0' ,
ADD COLUMN `carnival_lost_score` BIGINT(20) NULL DEFAULT '0';

ALTER TABLE `super_cycle_war_realm` 
ADD COLUMN `carnival_rob_score` BIGINT(20) NULL DEFAULT '0' ,
ADD COLUMN `carnival_lost_score` BIGINT(20) NULL DEFAULT '0';

 CREATE TABLE `super_carnival_user_score_incc_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0' COMMENT '服务器id',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家id',
  `score` bigint(20) DEFAULT '0' COMMENT '积分',
  PRIMARY KEY (`id`),
  KEY `war_id_normal` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='激战争夺殿玩家战斗积分记录';
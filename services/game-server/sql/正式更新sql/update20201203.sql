
CREATE TABLE `dungeon_explorer_activity_state`  (
  `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
  `start_time` bigint(20) NULL DEFAULT NULL COMMENT '开始时间',
  `finished` int(11) NOT NULL DEFAULT 0 COMMENT '是否完成，1：完成',
  `data` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '扩展数据',
  `period` int(11) NULL DEFAULT 0 COMMENT '程序用:期数',
  PRIMARY KEY (`activity_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索活动状态数据表';


CREATE TABLE `mail_dungeon_explorer_rank_reward`  (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT 0,
  `content` bigint(20) NOT NULL DEFAULT 0,
  `reward` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `send_time` bigint(20) NULL DEFAULT NULL,
  `score` bigint(20) NULL DEFAULT 0 COMMENT '玩家积分',
  `activity_id` bigint(20) NULL DEFAULT 0 COMMENT '活动id',
  `user_rank` int(11) NOT NULL COMMENT '玩家排名',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id_normal`(`user_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索排行奖励邮件';

CREATE TABLE `operation_attack_dungeon_item_stat`  (
  `id` bigint(20) NOT NULL COMMENT '活动场次',
  `lv1_count` int(11) NULL DEFAULT 0 COMMENT '等级1道具使用数',
  `lv2_count` int(11) NULL DEFAULT 0 COMMENT '等级2道具使用数',
  `lv3_count` int(11) NULL DEFAULT 0 COMMENT '等级3道具使用数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢攻击增益道具使用统计日志';


CREATE TABLE `operation_hp_dungeon_item_stat`  (
  `id` bigint(20) NOT NULL COMMENT '活动场次',
  `lv1_count` int(11) NULL DEFAULT 0 COMMENT '等级1道具使用数',
  `lv2_count` int(11) NULL DEFAULT 0 COMMENT '等级2道具使用数',
  `lv3_count` int(11) NULL DEFAULT 0 COMMENT '等级3道具使用数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢血量增益道具使用统计日志';

CREATE TABLE `user_dungeon_explorer_act`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '所属玩家ID',
  `activity_id` bigint(20) UNSIGNED NOT NULL COMMENT '活动ID',
  `enter_time` bigint(20) UNSIGNED NOT NULL COMMENT '第一次参与活动时间',
  `main_city_level` int(11) NOT NULL COMMENT '玩家参加活动时的主堡等级',
  `period` int(11) NOT NULL COMMENT '活动期数，用来记录上次的排行数据',
  `part_num` int(11) NOT NULL DEFAULT 0 COMMENT '零件个数，依赖此内容产生排行',
  `layers` int(11) NOT NULL DEFAULT 1 COMMENT '当前地牢层数',
  `items` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '当前玩家获得的道具列表',
  `cur_buffs` varchar(2048) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '玩家当层的buff效果值',
  `buffs` varchar(2048) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '玩家buffIds',
  `can_enter_next_layer` int(11) NULL DEFAULT 0 COMMENT '是否可以进入下一层：默认为0：不可以，1：可以',
  `life_extension` int(4) NOT NULL DEFAULT 1 COMMENT '是否续命：默认为0:无需续命，1：需要弹出续命，2：已经续过命，不能再续命',
  `use_mojo_cnt` int(11) NULL DEFAULT 0 COMMENT '使用黄金开箱子的次数，活动清空',
  `all_open_status` int(11) NOT NULL DEFAULT 0 COMMENT '所有格子全开的状态',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_uid_actId,period`(`user_id`, `activity_id`, `period`) USING BTREE COMMENT 'uid'
) ENGINE = InnoDB AUTO_INCREMENT = 4 default CHARACTER SET = utf8 COMMENT = '用户地牢探索活动数据表';


CREATE TABLE `user_dungeon_explorer_army`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `soldier_map` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '编队数据,格式：gid,count,gid,count',
  `wounded_map` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '伤兵数据，格式：gid，count，gid，count',
  `saved_soldier_map` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '回兵基础值数据，格式：gid，count，gid，count',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索玩家编队数据表';

CREATE TABLE `user_dungeon_explorer_battle_report`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '所属玩家ID',
  `win` int(11) UNSIGNED NOT NULL COMMENT '是否胜利',
  `act_id` bigint(20) NOT NULL COMMENT '活动ID',
  `period` int(11) NOT NULL COMMENT '活动期数',
  `layer` int(11) NOT NULL DEFAULT 1 COMMENT '当前地牢层数',
  `happen_time` int(11) UNSIGNED NOT NULL COMMENT '参与时间',
  `soldier_pop` int(11) NULL DEFAULT 0 COMMENT '士兵数目',
  `soldier_power` int(11) NOT NULL DEFAULT 0 COMMENT '士兵战力',
  `lose_power` int(11) NOT NULL COMMENT '损失战力\r\n',
  `lose_soldier_pop` int(11) NOT NULL DEFAULT 0 COMMENT '损失士兵',
  `wounded_pop` int(11) NOT NULL DEFAULT 0 COMMENT '伤兵数',
  `kill_enemy_pop` int(11) NOT NULL COMMENT '杀敌数',
  `rewards` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '当前玩家获得的道具列表',
  `play_back_id` bigint(20) NULL DEFAULT 0 COMMENT '录像id',
  `monster_id` int(11) NULL DEFAULT NULL COMMENT '怪物ID',
  `monster_level` int(11) NULL DEFAULT NULL COMMENT '怪物等级',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_uid_actId_period`(`user_id`, `act_id`, `period`) USING BTREE COMMENT 'uid'
) ENGINE = InnoDB AUTO_INCREMENT = 3 default CHARACTER SET = utf8;


CREATE TABLE `user_dungeon_explorer_item_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户Id',
  `gid` int(11) NULL DEFAULT NULL COMMENT 'gid',
  `level` int(11) NULL DEFAULT NULL COMMENT 'level',
  `count` int(11) NULL DEFAULT NULL COMMENT 'count',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 default CHARACTER SET = utf8 COMMENT = '本次活动地牢获取的游戏内道具记录';


CREATE TABLE `user_dungeon_explorer_layer`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `layer_data` varchar(4096) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '地牢数据,数据组成：id(y*length+x),floorid,type,gid,level,cnt,otherinfos(依赖type数据格式不同),state,id(y*length+x),floorid,type,gid,level,cnt,otherinfors,state',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索玩家每层数据分布表';

ALTER TABLE `alliance_agenda_title_text` 
CHANGE COLUMN `zh_CN` `zh_CN` MEDIUMTEXT CHARACTER SET 'utf8' NULL DEFAULT NULL ,
CHANGE COLUMN `zh_TW` `zh_TW` MEDIUMTEXT CHARACTER SET 'utf8' NULL DEFAULT NULL ,
CHANGE COLUMN `en_US` `en_US` MEDIUMTEXT CHARACTER SET 'utf8' NULL DEFAULT NULL ,
CHANGE COLUMN `zh_HK` `zh_HK` MEDIUMTEXT CHARACTER SET 'utf8' NULL DEFAULT NULL ,
CHANGE COLUMN `jp_JP` `jp_JP` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `ko_KR` `ko_KR` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `de` `de` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `ar` `ar` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `nl` `nl` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `fr` `fr` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `es` `es` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `pt` `pt` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `ru` `ru` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `indo` `indo` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `th` `th` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `VN` `VN` MEDIUMTEXT NULL DEFAULT NULL ;


ALTER TABLE `alliance_agenda_comment_text` 
CHANGE COLUMN `zh_CN` `zh_CN` MEDIUMTEXT CHARACTER SET 'utf8' NULL DEFAULT NULL ,
CHANGE COLUMN `zh_TW` `zh_TW` MEDIUMTEXT CHARACTER SET 'utf8' NULL DEFAULT NULL ,
CHANGE COLUMN `en_US` `en_US` MEDIUMTEXT CHARACTER SET 'utf8' NULL DEFAULT NULL ,
CHANGE COLUMN `zh_HK` `zh_HK` MEDIUMTEXT CHARACTER SET 'utf8' NULL DEFAULT NULL ,
CHANGE COLUMN `jp_JP` `jp_JP` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `ko_KR` `ko_KR` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `de` `de` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `ar` `ar` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `nl` `nl` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `fr` `fr` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `es` `es` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `pt` `pt` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `ru` `ru` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `indo` `indo` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `th` `th` MEDIUMTEXT NULL DEFAULT NULL ,
CHANGE COLUMN `VN` `VN` MEDIUMTEXT NULL DEFAULT NULL ;



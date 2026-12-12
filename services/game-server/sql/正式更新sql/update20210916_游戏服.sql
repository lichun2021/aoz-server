CREATE TABLE `mail_team_racing_rank_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


 CREATE TABLE `mail_team_racing_top_ten` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


 CREATE TABLE `mail_team_racing_untake_reward` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(5000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `activity_type` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `value1` int(5) DEFAULT '0',
  `value2` int(5) DEFAULT '0',
  `value3` int(5) DEFAULT '0',
  `value4` int(5) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


 CREATE TABLE `team_racing_activity_state` (
   `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
   `start_time` int(11) DEFAULT NULL COMMENT '开始时间',
   `end_match_second` int(11) DEFAULT NULL COMMENT '结束匹配秒时间戳',
   `end_fight_second` int(11) DEFAULT NULL COMMENT '结束战斗秒时间戳',
   `end_show_second` int(11) DEFAULT NULL COMMENT '结束展示秒时间戳',
   `group_id` int(11) DEFAULT NULL COMMENT '分组Id',
   `is_send_reward` int(11) NOT NULL DEFAULT '0' COMMENT '是否发奖,0:没有,1:已经发奖',
   `update_time` int(11) DEFAULT NULL COMMENT '创建时间字段',
   `is_send_lvl_reward` int(11) NOT NULL DEFAULT '0' COMMENT '是否补发奖励,0:没有,1:已经发奖',
   `is_send_reward_all_success` int(11) NOT NULL DEFAULT '0' COMMENT '是否完成了所有奖励的发放',
   `is_clear_apply_request` int(11) DEFAULT '0' COMMENT '是不是战斗期删除了所有的入队申请',
   PRIMARY KEY (`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='组队竞赛活动状态数据表';

 CREATE TABLE `team_racing_join_request` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL,
   `team_id` bigint(20) DEFAULT NULL COMMENT '小队Id',
   `req_time` bigint(20) DEFAULT '0' COMMENT '申请时间',
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   PRIMARY KEY (`id`) USING BTREE,
   KEY `idx_team_id` (`team_id`,`activity_id`) USING BTREE,
   KEY `idx_uid` (`user_id`,`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='加入组队申请数据表';

 CREATE TABLE `team_racing_team_info` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `name` varchar(100) DEFAULT NULL COMMENT '队名',
   `short_name` varchar(1000) DEFAULT NULL COMMENT '短队名',
   `language` int(10) DEFAULT NULL COMMENT '队长的语言',
   `alli_id` bigint(20) DEFAULT NULL COMMENT '队长的联盟id',
   `member_num` int(10) DEFAULT '0' COMMENT '队员数目',
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   `score` bigint(20) DEFAULT NULL COMMENT '当前分值',
   `mvp_score` int(11) DEFAULT NULL COMMENT 'mvp积分',
   `update_time` bigint(20) DEFAULT NULL COMMENT '更新时间:毫秒',
   PRIMARY KEY (`id`) USING BTREE,
   UNIQUE KEY `idx_name` (`activity_id`,`name`) USING BTREE,
   KEY `idx_member_num_act_id` (`activity_id`,`member_num`,`alli_id`) USING BTREE,
   KEY `idx_actId` (`activity_id`,`member_num`,`language`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `user_team_racing_act` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL DEFAULT '0',
   `activity_id` bigint(20) NOT NULL DEFAULT '0',
   `enter_time` bigint(20) DEFAULT '0',
   `team_id` bigint(20) DEFAULT '0' COMMENT '所属队伍Id',
   `team_rank` bigint(20) DEFAULT '0' COMMENT '角色:队长,1;队员,0;被踢出,-1;队伍解散:-2;主动离开,-3,后面三个状态均作为记录',
   `mvp` int(11) DEFAULT NULL COMMENT 'mvp标识,1=mvp,其他=普通',
   `refresh_time` int(11) DEFAULT NULL COMMENT '每日刷新时间',
   `daily_low_trap` int(10) DEFAULT '0' COMMENT '玩家道具抽车',
   `daily_mojo_trap` int(10) DEFAULT '0' COMMENT '玩家黄金抽卡',
   `daily_hig_trap` int(10) DEFAULT '0' COMMENT '玩家礼包抽卡',
   `total_low_trap` int(10) DEFAULT '0',
   `total_mojo_trap` int(10) DEFAULT '0',
   `total_hig_trap` int(10) DEFAULT '0',
   `fight_num` int(10) DEFAULT '0',
   `game_score` bigint(20) DEFAULT '0' COMMENT '战斗的分值,增加值同时像商店积分累加',
   `store_score` bigint(20) DEFAULT '0' COMMENT '购买时会扣除当前积分',
   `lvl_rwds` varchar(100) DEFAULT '',
   `max_score` bigint(20) DEFAULT '0' COMMENT '玩家当前活动最高积分,仅在战斗期产生了大于此值时更新',
   `decompose_list` varchar(100) DEFAULT '',
   `game_key` varchar(100) DEFAULT '',
   `finish_tutorial` tinyint(4) DEFAULT '0',
   `hang_up_time` bigint(20) DEFAULT '0' COMMENT '挂机时间',
   `hang_up_cnt` int(10) DEFAULT '0' COMMENT '挂机获得数',
   `is_record_used_motor` int(11) DEFAULT '0' COMMENT '进队时的等级同步1,第一次战斗发生时的等级设置2,默认值0',
   `used_motor_level` int(11) DEFAULT NULL COMMENT '匹配使用的车等级数据',
   `used_motor_color` int(11) DEFAULT NULL COMMENT '匹配使用的车品质等级数据',
   `motor_color_when_fight` int(11) DEFAULT NULL COMMENT '战斗使用的车品质等级数据',
   `motor_level_when_fight` int(11) DEFAULT NULL COMMENT '战斗使用的车等级数据',
   `team_score_rwds` varchar(100) DEFAULT '',
   `need_forbidden_times` int(11) DEFAULT NULL COMMENT '出现s后限制计次',
   `already_get_conf_ids` varchar(2048) DEFAULT NULL COMMENT '已经抽到的车型品质数据',
   `is_send_untake_reward` int(11) DEFAULT '0' COMMENT '是否领取了为零的里程碑奖励',
   `daily_try_times` int(11) DEFAULT '0' COMMENT '玩家试玩次数',
   PRIMARY KEY (`id`) USING BTREE,
   UNIQUE KEY `idx_uid_actId` (`user_id`,`activity_id`) USING BTREE,
   KEY `idx_tid_actId` (`team_id`,`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户组队副本表';

 CREATE TABLE `user_team_racing_motor_info` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户Id',
   `conf_id` int(10) DEFAULT '0' COMMENT '所属于的配置id',
   `gid` int(10) DEFAULT '0' COMMENT '用来显示用的id',
   `level` int(10) DEFAULT '0' COMMENT '等级',
   `color` int(10) DEFAULT '0' COMMENT '品质条目id',
   `xp` int(10) DEFAULT '0' COMMENT '提升值',
   `oil` float DEFAULT '0' COMMENT '油量',
   `speed` float DEFAULT '0' COMMENT '速度',
   `used` tinyint(4) DEFAULT '0' COMMENT '是不是被使用',
   `grow` int(10) DEFAULT '0' COMMENT '增强数值',
   `grow_oil` float DEFAULT '0' COMMENT '增长率',
   `grow_speed` float DEFAULT '0' COMMENT '速度增长率',
   `is_new` tinyint(4) DEFAULT '1' COMMENT '是不是新抽到的',
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   PRIMARY KEY (`id`) USING BTREE,
   KEY `user_id` (`user_id`,`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 CREATE TABLE `user_team_racing_score_log` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户ID',
   `run_idx` int(10) DEFAULT '0' COMMENT '购买的条目的id',
   `run_score` int(10) DEFAULT '0' COMMENT '购买条目中的个数',
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   PRIMARY KEY (`id`) USING BTREE,
   KEY `user_id` (`user_id`,`activity_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

alter table `user_info_ext`
add column `titan_skin_queen_popup` tinyint DEFAULT 0 COMMENT '赛车活动的泰坦女王皮肤弹窗' after `titan_skin_popup_rewarded`;







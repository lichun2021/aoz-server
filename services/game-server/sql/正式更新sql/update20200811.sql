ALTER TABLE troop_info add automatic_kill_monster_index int;

ALTER TABLE user_vip ADD weekcard_daily_next_reward_time bigint;
	
CREATE TABLE `automatic_kill_monster` (
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `min_level` int(10) DEFAULT '0' COMMENT '打怪的最小等级，以0起始',
  `max_level` int(10) DEFAULT '0' COMMENT '打怪的最大等级，以0起始',
  `max_queue` int(10) DEFAULT '0' COMMENT '打怪最大队列数',
  `soliders1` varchar(1000) DEFAULT '' COMMENT '第一队列的部队数据',
  `soliders2` varchar(1000) DEFAULT '' COMMENT '第二队列的部队数据',
  `soliders3` varchar(1000) DEFAULT '' COMMENT '第三队列的部队数据',
  `soliders4` varchar(1000) DEFAULT '' COMMENT '第四队列的部队数据',
  `end_time` int(10) DEFAULT '0' COMMENT '打怪结束的时间戳',
  `items` varchar(1000) DEFAULT '' COMMENT '打怪行军的相关道具',
  `click_count` int(10) DEFAULT '0' COMMENT '打怪次数',
  `auto_state` int(10) DEFAULT '0' COMMENT '打怪状态，共18种，详见AutomaticKillMonsterEnum',
  `click_times` int(10) DEFAULT '0' COMMENT '打怪状态的时间戳',
  `total_time` int(10) DEFAULT '0' COMMENT '最近一趟打怪使用的时间',
  `used_items` varchar(1000) DEFAULT '' COMMENT '本次使用的打怪行军的相关道具',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `automatic_kill_monster_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `auto_state` int(10) NOT NULL DEFAULT '0' COMMENT '打怪状态，共18种，详见AutomaticKillMonsterEnum',
  `battle_time` int(10) NOT NULL DEFAULT '0' COMMENT '一趟打怪的开始时间',
  `monster_lv` int(10) NOT NULL DEFAULT '0' COMMENT '怪的等级，以0起始',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `automatic_kill_monster_log_gmt` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '玩家id',
  `auto_state` int(10) NOT NULL DEFAULT '0' COMMENT '打怪状态，共18种，详见AutomaticKillMonsterEnum',
  `battle_time` int(10) NOT NULL DEFAULT '0' COMMENT '一趟打怪的开始时间',
  `monster_lv` int(10) NOT NULL DEFAULT '0' COMMENT '怪的等级，以0起始',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
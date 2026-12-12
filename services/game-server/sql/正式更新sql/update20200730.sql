ALTER TABLE `npc_node` ADD INDEX `node_id` (`node_id` ASC);


CREATE TABLE `user_cumulative_login_act`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '所属玩家ID',
  `activity_id` bigint(20) UNSIGNED NOT NULL COMMENT '活动ID',
  `enter_time` bigint(20) UNSIGNED NOT NULL COMMENT '第一次参与活动时间',
  `login_time` int(11) NOT NULL COMMENT '登录时间，单位：秒',
  `cumulative_days` int(11) NOT NULL DEFAULT 1 COMMENT '累积登录的天数',
  `reward_state` int(11) NOT NULL DEFAULT 1 COMMENT '玩家奖励状态：可领取=1，已经领取=0',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_uid`(`user_id`) USING BTREE COMMENT 'uid'
) ENGINE = InnoDB DEFAULT CHARACTER SET = utf8 COMMENT = '用户累积登录活动记录表';

CREATE TABLE `rank_board_daily_reward` (
  `user_id` bigint NOT NULL COMMENT '用户id,主键',
  `last_star_reward_time` bigint DEFAULT '0' COMMENT '最近一次领取星球榜奖励的时间戳',
  `last_world_reward_time` bigint DEFAULT '0' COMMENT '最近一次领取本服榜奖励的时间戳',
  `star_reward_status` tinyint DEFAULT '0' COMMENT '是否能领取星球榜奖励,true:可以 false：不可以',
  `world_reward_status` tinyint DEFAULT '0' COMMENT '是否能领取本服榜奖励,true:可以 false：不可以',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB CHARSET=utf8;
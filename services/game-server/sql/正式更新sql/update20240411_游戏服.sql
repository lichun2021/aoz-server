ALTER TABLE `user_community_activity`
  ADD COLUMN `reward_time` BIGINT(20) DEFAULT 0 NULL COMMENT '领奖时间'; 
ALTER TABLE user_info_ext ADD web_welfare_center_unique_reward_time bigint(20) DEFAULT 0 NULL;
ALTER TABLE user_info_ext ADD web_welfare_center_daily_reward_time bigint(20) DEFAULT 0 NULL;
ALTER TABLE `group_purchasing_user_score`
  ADD COLUMN `alliance_new_tips` VARCHAR(100) NULL AFTER `finish_new_tips`,
  ADD COLUMN `server_new_tips` VARCHAR(100) NULL AFTER `alliance_new_tips`; 


alter table alliance_treasure_info
    add buff_reward_time int default 0 null;

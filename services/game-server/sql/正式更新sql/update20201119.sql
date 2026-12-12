ALTER TABLE `zombie_pet` 
ADD COLUMN `can_date_count` int(11) DEFAULT '0' COMMENT '可以约会的总次数' ,
ADD COLUMN `today_date_count` int(11) DEFAULT '0' COMMENT '今天已经约会的次数' ,
ADD COLUMN `collect_gid` varchar(3000) DEFAULT ''  COMMENT '剧情收集' ,
ADD COLUMN `random_cd` int(11) DEFAULT '0' COMMENT '随机小剧情cd时间' ,
ADD COLUMN `group_reward` varchar(1000) NOT NULL default '' COMMENT '剧情收集奖励领取情况';

ALTER TABLE `user_td_endless`
Add COLUMN `powers` varchar(256) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '顺序：buildingPower,techPower,heroPower,eqipPower' AFTER `selected_born_item_data`;

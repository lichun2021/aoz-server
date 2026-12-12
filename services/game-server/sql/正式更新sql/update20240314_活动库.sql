ALTER TABLE `server_valve` 
ADD COLUMN `show_act_item_rate` VARCHAR(200) DEFAULT '6' NULL COMMENT '按语言显示活动中的抽奖概率'; 

ALTER TABLE `server_valve` 
ADD COLUMN `show_item_rate` VARCHAR(200) DEFAULT '6' NULL COMMENT '按语言显示宝箱的道具概率';
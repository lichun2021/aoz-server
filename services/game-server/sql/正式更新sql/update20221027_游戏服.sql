 ALTER TABLE `topic_info` 
   ADD COLUMN `deco_building` VARCHAR(1000) COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '海岛装饰' AFTER `bighit` , 
   ADD COLUMN `deco_dock` VARCHAR(1000) COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '海岛码头' AFTER `deco_building`; 

CREATE TABLE `user_catch_fish_act_history` (
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '角色ID',
  `fish_collection` VARCHAR(5000) DEFAULT NULL COMMENT '历史图鉴',
  PRIMARY KEY (`user_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8 COMMENT='捕鱼活动历史记录';

create index alliance_id
    on alliance_raid_flag_user (alliance_id);

create index war_id
    on alliance_raid_flag_user (war_id);

create index gid
    on payment_order (gid);

ALTER TABLE `alliance_agenda` 
ADD COLUMN `istop` TINYINT(4) NULL DEFAULT '0';

create index war_id
    on battle_field_replay_record (war_id);



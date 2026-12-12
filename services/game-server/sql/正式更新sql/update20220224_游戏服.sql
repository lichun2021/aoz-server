ALTER TABLE `troop_info` 
ADD COLUMN `transport_succ` TINYINT(4) DEFAULT 0 NULL AFTER `used_uranium_monster_item`; 

CREATE TABLE `user_daily_transport` (
  `user_id` BIGINT (20) NOT NULL,
  `assist_count` INT (11) DEFAULT 0 COMMENT '援助他人次数',
  `assist_me_count` INT (11) DEFAULT 0 COMMENT '被援助次数',
  `update_time` BIGINT (20) DEFAULT 0 COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `automatic_kill_monster` ADD COLUMN `time_limit_in_minute` INT NULL DEFAULT 0 COMMENT '最大行军距离，单位是分钟，0表示无限制' AFTER `max_queue`;

update zombie_tech set techs = "" where user_id  > 0;

CREATE TABLE `payment_refund` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增ID',
  `user_id` bigint(20) DEFAULT NULL COMMENT '退款的uid(游戏服)',
  `source_order_id` varchar(1000) DEFAULT '' COMMENT '退款订单(第三方平台)',
  `refund_time` bigint(20) DEFAULT NULL COMMENT '退款时间',
  `gid` int(11) DEFAULT '0' COMMENT '扣除物品gid',
  `lvl` int(11) DEFAULT '0' COMMENT '扣除物品lvl',
  `old_cnt` bigint(20) DEFAULT '0' COMMENT '扣除之前的数量',
  `new_cnt` bigint(20) DEFAULT '0' COMMENT '扣除之后的数量',
  `need_sub_cnt` bigint(20) DEFAULT '0' COMMENT '需要扣除的数量',
  `real_sub_cnt` bigint(20) DEFAULT '0' COMMENT '实际扣除的数量=old_cnt-new_cnt',
  `create_time` bigint(20) DEFAULT '0' COMMENT '游戏服扣除订单奖励时间',
  `currency_ammount` float DEFAULT '0' COMMENT '订单金额',
  `extra_mojo` bigint(20) DEFAULT '0',
  `extra_free_mojo` bigint(20) DEFAULT '0',
  `extra_food` bigint(20) DEFAULT '0',
  `extra_oil` bigint(20) DEFAULT '0',
  `extra_iron` bigint(20) DEFAULT '0',
  `extra_rareearth` bigint(20) DEFAULT '0',
  `payment_channel` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8;



CREATE TABLE `user_dungeon_pay_detail`  (
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `gid` int(11) NULL DEFAULT 0 COMMENT '购买商品ID',
  `state` int(11) NULL DEFAULT 0 COMMENT '购买状态',
  `reward` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '购买时对应的普通奖励数据',
  `buff_data` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '购买含有buff随机效果的内容',
  `payment_type` int(11) NULL DEFAULT NULL COMMENT '购买的支付类型',
  `last_update_second` int(11) NULL DEFAULT 0 COMMENT '最后更新时间',
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_uid_gid`(`user_id`, `gid`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '地牢探索直购详情';

ALTER TABLE `topic_info` 
ADD COLUMN `titan` VARCHAR(3000) NULL DEFAULT '';
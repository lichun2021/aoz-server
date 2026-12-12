CREATE TABLE `vn_upay_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'cpOrderId',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `gid` int(11) NULL DEFAULT NULL COMMENT 'cp商品ID',
  `payment_channel` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'upay支付的渠道',
  `status` tinyint(4) NULL DEFAULT 0 COMMENT '状态',
  `other_status` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '异常状态',
  `create_time` bigint(20) NULL DEFAULT NULL COMMENT '创建订单时间戳',
  `callback_time` bigint(20) NULL DEFAULT NULL COMMENT '成功回调时间戳',
  `fee_point_str` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '下单的计费点',
  `amount` float NULL DEFAULT 0 COMMENT '本字段为美元金额字段',
  `vn_amount` int(20) NULL DEFAULT 0 COMMENT '本字段为越南金额字段',
  `upay_call_back_params` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '对方回调所有参数',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = 'upay用户下单到游戏支付订单';
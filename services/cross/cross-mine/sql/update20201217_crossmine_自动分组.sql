CREATE TABLE `dungeon_explorer_server_group`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '数据主键Id',
  `act_id` bigint(20) NOT NULL COMMENT '活动Id',
  `server_id` int(11) NOT NULL DEFAULT 0 COMMENT '服务器Id',
  `group_id` int(11) NULL DEFAULT NULL COMMENT '所属分组Id',
  `period` int(11) NULL DEFAULT NULL COMMENT '活动期数数据',
  `create_time_int` int(20) NULL DEFAULT NULL COMMENT '创建时间戳，单位：秒',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_sid_period_actId`(`server_id`, `period`, `act_id`) USING BTREE COMMENT '分组信息索引'
) ENGINE = InnoDB default CHARACTER SET = utf8;

CREATE TABLE `dungeon_explorer_auto_group_flag`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `status` int(11) NULL DEFAULT NULL COMMENT '扫描状态',
  `time_int` int(11) NULL DEFAULT NULL COMMENT '当前时间的int',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8  COMMENT = '自动分组状态';
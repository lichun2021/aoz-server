CREATE TABLE `user_gm_message_session` (
  `user_id` bigint(20) NOT NULL,
  `open_time` bigint(20)  DEFAULT NULL COMMENT '开启时间',
  `close_time` bigint(20)  DEFAULT NULL COMMENT '关闭时间',
  `status` tinyint(4) DEFAULT '0' COMMENT '1表示开启状态 0表示关闭',
  `server_id` int(11)  DEFAULT '0' COMMENT '服务器id',
  `allow_user_talk` int(11)  DEFAULT '0' COMMENT '是否允许玩家输入',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_gm_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `send_time` bigint(20)  DEFAULT NULL COMMENT '消息发送时间',
  `gm` int(11)  DEFAULT NULL COMMENT '是否是gm 1表示是gm',
  `is_read` tinyint(4) DEFAULT '0' COMMENT '1表示已读',
  `message` text,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `server_valve` 
ADD COLUMN `google_trans_url` VARCHAR(100) NULL DEFAULT '' AFTER `open_deco`;

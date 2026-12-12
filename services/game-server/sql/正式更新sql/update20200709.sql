CREATE TABLE `mail_bind_email` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) DEFAULT '0',
  `content` bigint(20) DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `value1` varchar(2000) DEFAULT '' comment '1表示提醒邮件, 2表示绑定成功带奖励邮件',
  `value2` varchar(2000) DEFAULT '' comment '邮件地址',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='绑定相关的邮件';

CREATE TABLE `user_bind_email` (
  `user_id` bigint(20) NOT NULL,
  `remind_time` bigint(20) DEFAULT NULL comment '最近一次提醒绑定的时间',
  `active_time` bigint(20) DEFAULT NULL comment '发送绑定邮件的时间',
  `frozen_time` bigint(20) NOT NULL DEFAULT '0' comment '发送解绑邮件的时间',
  `reward_time` bigint(20) NOT NULL DEFAULT '0' comment '领取绑定奖励时间',
  `email_addr` varchar(200) DEFAULT '' comment '绑定成功的邮箱',
  `active_email_addr` varchar(200) DEFAULT '' comment '正在绑定过程中的邮箱',
  PRIMARY KEY (`user_id`),
  KEY `email_addr_idx` (`email_addr`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='玩家绑定邮箱相关信息';

ALTER TABLE `mail_activity` 
CHANGE COLUMN `reward` `reward` VARCHAR(5000) NULL DEFAULT NULL ;
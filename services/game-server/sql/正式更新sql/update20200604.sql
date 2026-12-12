CREATE TABLE `mail_group_chat_audit` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL comment '邮件发送者的user_id',
  `sender` bigint(20) NOT NULL comment '邮件发送者的user_id',
  `receiver` bigint(20) NOT NULL comment '邮件接收者的user_id',
  `mail_type` int(5) NOT NULL comment '邮件类型，聊天类型有GroupChat和SingleChat两种',
  `send_time` int(10) DEFAULT '0' comment '本表中缓存的邮件尚未发送,此字段并未赋值',
  `title` bigint(20) DEFAULT '0' comment '邮件的title_id',
  `content` bigint(20) DEFAULT '0' comment 'mail_text表中的content_id',
  `reward` varchar(1000) DEFAULT NULL comment '邮件附带的奖励',
  `alliance_id` bigint(20) DEFAULT '0' comment '联盟id',
  `topic_id` varchar(20) DEFAULT NULL comment 'topic_id==0的为新开的聊天,否则为已有聊天邮件基础上的后续聊天',
  `alliance_short_name` varchar(45) DEFAULT NULL comment '联盟的缩写',
  `group_id` bigint(20) NOT NULL DEFAULT '0' comment 'group_id==0的为全联盟聊天,否则为群组聊天',
  `leave_user` bigint(20) NOT NULL DEFAULT '0' comment '继承自GroupChatMail,本表中未用到',
  `at_user_id` bigint(20) NOT NULL DEFAULT '0' comment '继承自GroupChatMail,本表中未用到',
  `create_user` bigint(20) NOT NULL DEFAULT '0' comment '继承自GroupChatMail,本表中未用到',
  `join_user` text NOT NULL comment '继承自GroupChatMail,本表中未用到',
  `members` text NOT NULL comment '群组聊天成员的user_id',
  `content_str` varchar(10000) DEFAULT NULL comment 'base64后的聊天内容',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 comment='多人聊天的未发送邮件记录';


CREATE TABLE `activity_accumulate_consume_state` (
  `activity_id` bigint(20) NOT NULL comment '活动ID',
  `start_send_mail_time` int(11) DEFAULT NULL comment '开始发送未领奖邮件时间',
  `finish_send_mail_time` int(11) DEFAULT NULL comment '结束发送未领奖邮件是一件',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='累计消费活动发送未领奖邮件记录';
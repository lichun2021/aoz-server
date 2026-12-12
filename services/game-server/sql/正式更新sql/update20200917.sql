CREATE TABLE `alliance_agenda_title_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` text CHARACTER SET utf8,
  `zh_TW` text CHARACTER SET utf8,
  `en_US` text CHARACTER SET utf8,
  `zh_HK` text CHARACTER SET utf8,
  `jp_JP` text,
  `ko_KR` text,
  `default_lan` tinyint(4) DEFAULT '0' COMMENT '默认语言',
  `de` text,
  `ar` text,
  `nl` text,
  `fr` text,
  `es` text,
  `pt` text,
  `ru` text,
  `indo` text,
  `th` text,
  `VN` text,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `alliance_agenda_comment_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` text CHARACTER SET utf8,
  `zh_TW` text CHARACTER SET utf8,
  `en_US` text CHARACTER SET utf8,
  `zh_HK` text CHARACTER SET utf8,
  `jp_JP` text,
  `ko_KR` text,
  `default_lan` tinyint(4) DEFAULT '0' COMMENT '默认语言',
  `de` text,
  `ar` text,
  `nl` text,
  `fr` text,
  `es` text,
  `pt` text,
  `ru` text,
  `indo` text,
  `th` text,
  `VN` text,
  `IT` text,
  `tr` text,
  `se` text,
  `heb` text,
  `po` text,
  `my` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE  `alliance_agenda` 
Add title_text_id int(11) DEFAULT '0',
Add content_text_id int(11) DEFAULT '0';



CREATE TABLE `activity_accumulate_payment_state` (
  `activity_id` bigint(20) NOT NULL comment '活动ID',
  `start_send_mail_time` int(11) DEFAULT NULL comment '开始发送未领奖邮件时间',
  `finish_send_mail_time` int(11) DEFAULT NULL comment '结束发送未领奖邮件是一件',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 comment='累计充值活动发送未领奖邮件记录';

 alter table automatic_kill_monster add column `soliders5` varchar(1000) DEFAULT '' COMMENT '第五队列的部队数据' AFTER `soliders4`;
ALTER TABLE `battle_chat_topic` 
ADD COLUMN `text_id` BIGINT NULL DEFAULT -1 AFTER `emoji`;

CREATE TABLE `battle_chat_topic_content_text` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `send_time` int(11) DEFAULT '0',
  `zh_CN` text,
  `zh_TW` text,
  `en_US` text,
  `zh_HK` text,
  `jp_JP` text,
  `ko_KR` text,
  `default_lan` tinyint(4) DEFAULT '0',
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `battle_chat_topic_content_text_translate` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `content_id` bigint(20) DEFAULT NULL,
  `tran_lan` int(10) DEFAULT '0',
  `tran_text` longtext,
  PRIMARY KEY (`id`),
  KEY `content_id` (`content_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `battle_chat_comment` 
ADD COLUMN `text_id` BIGINT NULL DEFAULT -1 AFTER `emoji`;

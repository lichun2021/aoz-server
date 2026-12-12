alter table `operate_farm_high_energe_log`
add column `level_7` int(11) DEFAULT '0',
add column `level_8` int(11) DEFAULT '0',
add column `level_9` int(11) DEFAULT '0';

alter table `mail_alliance_bounty_activity`
add column `title_text` varchar(2000) NOT NULL DEFAULT '' COMMENT '标题文本',
add column `content_text` varchar(2000) NOT NULL DEFAULT '' COMMENT '内容文本',
add column `left_column` varchar(200) NOT NULL DEFAULT '' COMMENT '左列的名称',
add column `right_column` varchar(200) NOT NULL DEFAULT '' COMMENT '右列的名称',
add column `ranks` varchar(3000) NOT NULL DEFAULT '' COMMENT '前10名的json字符串';
create table `alliance_treasure_event_status` (
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`begin_time` int NOT NULL DEFAULT '0' COMMENT '活动的开始时间戳，单位秒',
`end_time` int NOT NULL DEFAULT '0' COMMENT '活动的结束时间戳，单位秒',
`preview_mail_status` tinyint NOT NULL DEFAULT '0' COMMENT '预告邮件的发送情况，0=未发送或活动已过期，1=已发送',
`day_1_reward_status` tinyint NOT NULL DEFAULT '0' COMMENT '第一天的发放情况，0=未发放，1=已发放',
`day_2_reward_status` tinyint NOT NULL DEFAULT '0' COMMENT '第二天的发放情况，0=未发放，1=已发放',
`final_reward_status` tinyint NOT NULL DEFAULT '0' COMMENT '结束后未领奖励的发放情况，0=未发放，1=已发放',
PRIMARY KEY(`activity_id`)
) DEFAULT CHARSET=utf8;

alter table user_pve
add column `low_npc` varchar(100) DEFAULT '' COMMENT '自动生成过的野怪的等级记录' after `challenge_power`;

ALTER TABLE `ios_apn`
 ADD COLUMN `huawei_token` VARCHAR(1000) NULL DEFAULT '';
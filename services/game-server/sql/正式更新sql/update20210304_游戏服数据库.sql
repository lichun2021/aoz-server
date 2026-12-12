ALTER TABLE `payment_record` ADD INDEX `source` (`source` ASC) , ADD INDEX `source_order_id` (`source_order_id`(255) ASC) ;
ALTER TABLE `payment_order` ADD INDEX `order_id` (`order_id` ASC) ;

alter table `alliance_chat` add column
`share_hero` varchar(2000) DEFAULT '';

alter table `topic_info` add column
`share_hero` varchar(2000) DEFAULT '';

ALTER TABLE `mail_spy_active` 
ADD COLUMN `titans` text;

alter table
`user_sea_shop`
add column `shop_exchange_str` varchar(255) DEFAULT '';

CREATE TABLE `titan_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `name` varchar(200) DEFAULT NULL COMMENT '日志名称 upgrade_titan：进阶，upgrade_titan_level：升级，upgrade_titan_skill：升级技能，titan_add_stamina：使用体力药水',
  `gid` int(11) DEFAULT '0',
  `before_level` int(11) DEFAULT '0' COMMENT '升级前等级',
  `after_level` int(11) DEFAULT '0' COMMENT '升级后等级',
  `before_xp` int(11) DEFAULT '0' COMMENT '升级前经验',
  `after_xp` int(11) DEFAULT '0' COMMENT '升级后经验',
  `before_advance_level` int(11) DEFAULT '0' COMMENT '进阶前等级',
  `after_advance_level` int(11) DEFAULT '0' COMMENT '进阶后等级',
  `before_advance_stage` int(11) DEFAULT '0' COMMENT '进阶前小阶数',
  `after_advance_stage` int(11) DEFAULT '0' COMMENT '进阶后小阶数',
  `before_stamina` int(11) DEFAULT '0' COMMENT '使用体力药水前体力',
  `after_stamina` int(11) DEFAULT '0' COMMENT '使用体力药水后体力',
  `before_skill_level` int(11) DEFAULT '0' COMMENT '升级技能前技能等级',
  `after_skill_level` int(11) DEFAULT '0' COMMENT '升级技能后技能等级',
  `operate_time` int(11) DEFAULT '0' COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


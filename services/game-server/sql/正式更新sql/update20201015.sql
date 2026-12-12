ALTER TABLE `user_incity_war_activity` 
ADD COLUMN `refund` TINYINT NULL DEFAULT 0 COMMENT '是否根据上次活动的巨炮等级做了回收' AFTER `enter_city_level`,
ADD COLUMN `refund_count` INT NULL DEFAULT 0 COMMENT '回收的巨炮原件数量' AFTER `refund`;

CREATE TABLE `mail_incity_war_activity_refund` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT '0' COMMENT '活动id',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_incity_war_core_chip`  (
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '用户id',
  `level` int(11) NULL DEFAULT 0 COMMENT '核心等级',
  `exp` int(255) NULL DEFAULT 0 COMMENT '经验值',
  `point` int(11) NULL DEFAULT 0 COMMENT '强化点数',
  `upgrade_cost_sum` bigint(20) NULL DEFAULT 0 COMMENT '用户终生消耗原件数',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '核心芯片' ;

CREATE TABLE `user_incity_war_enhance_chip`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '用户id',
  `gid` int(11) NOT NULL COMMENT '强化芯片gid',
  `level` int(11) NULL DEFAULT 0 COMMENT '强化芯片等级，-1：尚未激活，0：激活，>0:当前等级',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_uid_gid`(`user_id`, `gid`) USING BTREE COMMENT 'uid索引'
) ENGINE = InnoDB default CHARACTER SET = utf8 COMMENT = '强化芯片';
CREATE TABLE `survival_war_user` (
  `id` bigint(20) NOT NULL,
  `recycle_item` tinyint(4) DEFAULT '0' COMMENT '回收先锋赛季部分道具',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE user_achieve ADD survival_war_ext varchar(100) DEFAULT '';

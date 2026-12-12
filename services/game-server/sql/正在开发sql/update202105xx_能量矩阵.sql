CREATE TABLE `user_matrix` (
  `user_id` bigint(20) NOT NULL,
  `levels` varchar(40) DEFAULT '' COMMENT '矩阵等级(-1未解锁，>=0为等级)',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `mail_spy_active`
ADD COLUMN `matrix`  varchar(40) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' AFTER `titans`;
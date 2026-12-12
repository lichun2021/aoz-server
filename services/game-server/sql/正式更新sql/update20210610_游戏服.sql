CREATE TABLE `titan_skin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `titan_type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `name` varchar(200) DEFAULT NULL COMMENT '泰坦名字',
  `gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0' COMMENT '皮肤星级',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`gid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `titan` 
ADD COLUMN `wear_skin` INT(11) DEFAULT '0' ;

ALTER TABLE `topic_info` 
ADD COLUMN `v1` VARCHAR(3000) DEFAULT '' ;

ALTER TABLE `user_info_ext` 
ADD COLUMN `titan_skin_popup_rewarded` INT(11) DEFAULT '0' COMMENT '泰坦皮肤弹窗是否已经领奖';
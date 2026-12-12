CREATE TABLE `taiqi_user_chn` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `taiqi_user_id` varchar(200) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `taiqi_user_chn` 
ADD INDEX t_id(`taiqi_user_id`);

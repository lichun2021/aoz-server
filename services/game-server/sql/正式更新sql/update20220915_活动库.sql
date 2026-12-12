alter table server_valve
    add cn_pay_rmb tinyint default 1 null;

CREATE TABLE `user_arab_view_show` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `time`  bigint(20) NOT NULL DEFAULT '0' COMMENT '增加时间',
   PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
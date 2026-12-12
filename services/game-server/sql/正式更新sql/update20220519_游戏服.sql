CREATE TABLE `titan_equip` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `titan_type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `gid` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `titan_equip_part` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `titan_type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `gid` int(11) DEFAULT '0',
  `equip_gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `titan_equip_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `titan_type` int(11) DEFAULT '0' COMMENT '泰坦类型',
  `gid` int(11) DEFAULT '0',
  `equip_gid` int(11) DEFAULT '0',
  `level` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `decorate_chris_tree_user`
ADD COLUMN `have_buy_ex_shops` VARCHAR(4096) NULL AFTER `last_update_time_int`;
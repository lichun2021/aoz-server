CREATE TABLE `operate_rpc_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `date_id` int(11) DEFAULT '0',
  `rpc_name` varchar(1000) DEFAULT NULL,
  `device_id` varchar(1000) DEFAULT NULL,
  `device_model` varchar(1000) DEFAULT NULL,
  `create_time` bigint(20) NOT NULL DEFAULT '0',
  `login_channel` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `date_id` (`date_id`),
  KEY `rpc_name` (`rpc_name`(255)),
  KEY `device_id` (`device_id`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `user_dungeon_explorer_act`
ADD COLUMN `clear_status` int(11) NOT NULL DEFAULT 0 COMMENT '可否扫荡,0:可以,1:完成了扫荡' AFTER `all_open_status`;

ALTER TABLE `user_dungeon_explorer_battle_report`
ADD COLUMN `type` int(11) NULL COMMENT '战报类型' AFTER `monster_level`;

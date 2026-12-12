

CREATE TABLE `user_team_racing_global_score` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `activity_id` bigint(20) DEFAULT NULL COMMENT '活动id',
   `group_id` int(11) DEFAULT NULL COMMENT '分组id',
   `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
   `user_name` varchar(100) DEFAULT NULL COMMENT '队伍名',
   `server_id` bigint(20) DEFAULT NULL COMMENT '服务器id',
   `score` bigint(20) DEFAULT NULL COMMENT '排行分数',
   `add_time` bigint(20) DEFAULT NULL COMMENT '最后增长时间',
   `alliance_id` bigint(20) DEFAULT NULL COMMENT '玩家联盟id',
   `alli_short_name` varchar(255) DEFAULT NULL COMMENT '联盟简称',
   PRIMARY KEY (`id`) USING BTREE,
   UNIQUE KEY `user_actId_idx` (`user_id`,`activity_id`),
   KEY `rank_idx` (`activity_id`,`group_id`,`score`,`add_time`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='个人组队竞赛跨服排行榜';

 ALTER TABLE `user_team_racing_global_score`
 ADD COLUMN `alli_full_name` VARCHAR(1000) NULL DEFAULT NULL AFTER `alli_short_name`;

 ALTER TABLE `user_team_racing_global_score`
 ADD COLUMN `cur_motor_color` INT(11) NULL DEFAULT 0 AFTER `alli_full_name`,
 ADD COLUMN `cur_motor_lv` INT(11) NULL DEFAULT 0 AFTER `cur_motor_color`;


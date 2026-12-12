alter table operate_tk_war_log
    add inspire_num int default 0 null;

alter table operate_tk_war_log
    add hunt_treasure_get_stams_num int default 0 null;

create table `hero_super_attri_log` (
`id` bigint NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0',
`hero_gid` int NOT NULL DEFAULT '0' COMMENT '英雄的gid',
`type` int NOT NULL DEFAULT '0' COMMENT '1表示重塑 2表示自选',
`cur_attr` varchar(200) NOT NULL DEFAULT '' COMMENT '当前每条属性在xml配置中的id',
`before_change_attr` varchar(200) NOT NULL DEFAULT '' COMMENT '重塑前每条属性在xml配置中的id',
`after_change_attr` varchar(200) NOT NULL DEFAULT '' COMMENT '重塑后每条属性在xml配置中的id',
`log_time` int NOT NULL DEFAULT '0' COMMENT '操作时间',
PRIMARY KEY(`id`),
KEY (`user_id`) USING BTREE
) DEFAULT CHARSET=utf8;
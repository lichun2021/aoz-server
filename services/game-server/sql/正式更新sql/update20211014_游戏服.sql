alter table `alliance_chat`
add column `share_troop_id` bigint default 0 comment '集结分享的pvp信息的id',
add column `is_cross_war` tinyint default 0 comment '是否为跨服的集结';

alter table `alliance_chat`
add column `assessed_power` int default 0 comment '战力评价分享，综合评分',
add column `part_power` varchar(500) default '' comment '战力评价分享，各部分评分',
add column `building_power` varchar(500) default '' comment '战力评价分享，建筑细分评分',
add column `equip_power` varchar(500) default '' comment '战力评价分享，装备细分评分',
add column `titan_power` varchar(500) default '' comment '战力评价分享，泰坦细分评分',
add column `zombie_power` varchar(500) default '' comment '战力评价分享，生化细分评分',
add column `hero_power` varchar(500) default '' comment '战力评价分享，副官细分评分';

alter table `topic_info`
add column `assessed_power` int default 0 comment '战力评价分享，综合评分',
add column `part_power` varchar(500) default '' comment '战力评价分享，各部分评分',
add column `building_power` varchar(500) default '' comment '战力评价分享，建筑细分评分',
add column `equip_power` varchar(500) default '' comment '战力评价分享，装备细分评分',
add column `titan_power` varchar(500) default '' comment '战力评价分享，泰坦细分评分',
add column `zombie_power` varchar(500) default '' comment '战力评价分享，生化细分评分',
add column `hero_power` varchar(500) default '' comment '战力评价分享，副官细分评分';
alter table user_alliance_bounty 
add column `total_refresh_count` int NOT NULL DEFAULT '0' COMMENT '刷新任务的总次数',
add column `total_refresh_mojo` int NOT NULL DEFAULT '0' COMMENT '刷新任务消耗的黄金';
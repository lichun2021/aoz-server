delete from system_conf where `name` = 'dungeon_rank_cache_num';
INSERT INTO `system_conf` (`name`,int_value1) VALUES ('dungeon_rank_cache_num', '10');
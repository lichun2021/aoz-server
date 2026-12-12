
update cross_alli_bounty_server set server_group = '428,429,430,431,432,433,434,435,436,437,443,444,445,446,447' where id=253;
delete from cross_alli_bounty_server where id = 254;
delete from cross_alli_bounty_server where id = 256;

update cross_alli_bounty_match set server_group_id=253 where activity_id=4487 and server_group_id=254 and id>0;
update cross_alli_bounty_match set server_group_id=253 where activity_id=4487 and server_group_id=256 and id>0;



update cross_alli_bounty set server_id=432, server_group_id=253 where activity_id=4487 and server_id=433 and id>0;
update cross_alli_bounty set server_id=432, server_group_id=253 where activity_id=4487 and server_id=446 and id>0;
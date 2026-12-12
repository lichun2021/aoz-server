ALTER TABLE `cross_alli_bounty`
DROP INDEX `alliance_activity` ,
ADD UNIQUE INDEX `alliance_activity` (`activity_id`, `alliance_id`) USING BTREE ;
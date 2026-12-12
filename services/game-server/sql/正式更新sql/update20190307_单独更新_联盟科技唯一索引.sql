ALTER TABLE `alliance_tech` 
DROP INDEX `alliance_id` ,
ADD UNIQUE INDEX `alliance_id` (`alliance_id` ASC, `gid` ASC);
;

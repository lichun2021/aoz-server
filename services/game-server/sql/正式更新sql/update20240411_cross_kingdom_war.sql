ALTER TABLE `survival_war_inspire` 
DROP INDEX `alliance_war` ,
ADD UNIQUE INDEX `war_alliance` (`war_id` ASC, `alli_id` ASC);
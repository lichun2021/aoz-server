ALTER TABLE `hero_officer`
ADD COLUMN `hero_fight2` bigint(20) DEFAULT '0' AFTER `hero_fight1`,
ADD COLUMN `hero_fight3` bigint(20) DEFAULT '0' AFTER `hero_fight2`;


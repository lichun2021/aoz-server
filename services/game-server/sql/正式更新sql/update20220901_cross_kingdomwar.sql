CREATE TABLE `three_kingdom_war_adjust` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `war_id` bigint(20) NOT NULL,
   `alliance_id` bigint(20) NOT NULL,
   `adjust` int(11) DEFAULT '0',
   `power` bigint(20) DEFAULT '0',
   `power_base` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `war_id` (`war_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;
 
 
ALTER TABLE `three_kingdom_war_node` 
ADD COLUMN `last_attack_time` bigint(20) DEFAULT NULL;

ALTER TABLE `three_kingdom_spy_info` 
ADD COLUMN `power` INT(11) NULL DEFAULT '0';
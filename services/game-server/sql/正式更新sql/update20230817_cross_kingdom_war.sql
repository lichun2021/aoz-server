
ALTER TABLE `expedition_war_troop`
ADD COLUMN `troop_power_limit` int(11) DEFAULT '0' AFTER `power`;

ALTER TABLE `legend_war_troop`
ADD COLUMN `troop_power_limit` int(11) DEFAULT '0' AFTER `power`;

ALTER TABLE `royal_war_troop`
ADD COLUMN `troop_power_limit` int(11) DEFAULT '0' AFTER `power`;
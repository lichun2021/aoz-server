ALTER TABLE `legend_war_node_city`
ADD COLUMN `city_decoration_effect` int(11) DEFAULT '0' AFTER `city_effect`;

ALTER TABLE `expedition_war_node_city`
ADD COLUMN `city_decoration_effect` int(11) DEFAULT '0' AFTER `city_effect`;

ALTER TABLE `royal_war_node_city`
ADD COLUMN `city_decoration_effect` int(11) DEFAULT '0' AFTER `city_effect`;
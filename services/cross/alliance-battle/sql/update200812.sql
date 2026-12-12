ALTER TABLE `cross_user_army` 
ADD INDEX `server_id` (`server_id` ASC);

ALTER TABLE `cross_user` 
ADD INDEX `server_id` (`server_id` ASC);

ALTER TABLE `alli_battle` 
ADD INDEX `attack_server_id` (`attack_server_id` ASC),
ADD INDEX `defend_server_id` (`defend_server_id` ASC),
ADD INDEX `declare_time` (`declare_time` ASC),
ADD INDEX `attack_alliance_id` (`attack_alliance_id` ASC),
ADD INDEX `defend_alliance_id` (`defend_alliance_id` ASC);
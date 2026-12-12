ALTER TABLE `mail_pvp` ADD server_id INT(11) DEFAULT 0 NOT NULL AFTER play_back_id;
ALTER TABLE `mail_pve` ADD server_id INT(11) DEFAULT 0 NOT NULL AFTER loc_gid;
ALTER TABLE `mail_spy_active` ADD server_id INT(11) DEFAULT 0 NOT NULL AFTER legend_battle_server;
ALTER TABLE `mail_activity_monster` ADD server_id INT(11) DEFAULT 0 NOT NULL AFTER loc_gid;
ALTER TABLE `mail_alliance_boss_pve` ADD server_id INT(11) DEFAULT 0 NOT NULL AFTER loc_gid;
ALTER TABLE `mail_pve_world_boss` ADD server_id INT(11) DEFAULT 0 NOT NULL AFTER loc_gid;

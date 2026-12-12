ALTER TABLE cross_user_army ADD fighter_tech text NULL;
ALTER TABLE cross_user_army ADD fighter_battle_info text NULL;

ALTER TABLE troop_info ADD fighter_number int(11) DEFAULT 0 NULL AFTER soldier;

alter table cross_user_army add fighter_advance_level varchar(200) default '' null;


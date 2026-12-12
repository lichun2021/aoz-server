CREATE TABLE `expedition_war_fighter_skin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `fighter_id` bigint(20) NOT NULL,
  `skin_gid` int(10) NOT NULL,
  `level` int(10) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `legend_war_fighter_skin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `fighter_id` bigint(20) NOT NULL,
  `skin_gid` int(10) NOT NULL,
  `level` int(10) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `royal_war_fighter_skin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `fighter_id` bigint(20) NOT NULL,
  `skin_gid` int(10) NOT NULL,
  `level` int(10) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `survival_war_fighter_skin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `fighter_id` bigint(20) NOT NULL,
  `skin_gid` int(10) NOT NULL,
  `level` int(10) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE three_kingdom_defend_formation ADD fighter_skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE three_kingdom_war_node ADD fighter_skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE three_kingdom_war_user ADD fighter_skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE valley_formation ADD fighter_skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE valley_war_node ADD fighter_skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE valley_war_user ADD fighter_skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE expedition_war_fighter ADD skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE legend_war_fighter ADD skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE royal_war_fighter ADD skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE survival_war_fighter ADD skin_gid int(11) NOT NULL DEFAULT 0;
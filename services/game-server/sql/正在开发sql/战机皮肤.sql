
CREATE TABLE `fighter_skin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `fighter_id` bigint(20) NOT NULL,
  `skin_gid` int(10) NOT NULL,
  `level` int(10) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user_fighter_skin_ad` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `state` varchar(2000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE alli_pve_troop_basic ADD fighter_skin_gid int(11) NOT NULL DEFAULT 0;

ALTER TABLE user_dungeon_explorer_army ADD fighter_skin_gid int(11) NOT NULL DEFAULT 0;
ALTER TABLE fighter ADD wear_skin_gid int(11) NOT NULL DEFAULT 0;

ALTER TABLE user_info_ext ADD fighter_skin_popup_rewarded int(11) NOT NULL DEFAULT 0 COMMENT '战机皮肤弹窗是否领奖' AFTER titan_skin_popup_rewarded;


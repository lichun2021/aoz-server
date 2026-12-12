ALTER TABLE `battle_chat_topic` 
ADD COLUMN `cate` INT(11) NULL DEFAULT '0' AFTER `text_id`;

ALTER TABLE `battle_chat_topic` 
ADD COLUMN `ew_servers` VARCHAR(2000) NULL DEFAULT '';

ALTER TABLE `expedition_war_flag_user`
ADD COLUMN `item_use` VARCHAR(200) NULL DEFAULT '';

ALTER TABLE `expedition_war_troop` 
ADD COLUMN `item_gids` VARCHAR(100) NULL DEFAULT '';

CREATE TABLE `expedition_war_prepare_alliance_buff` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL,
  `prepare_level` int(10) NOT NULL,
  `buff` varchar(500) NOT NULL DEFAULT '',
  `expire_time` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (alliance_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `expedition_war_prepare_alliance_skill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL,
  `skill_gid` int(10) NOT NULL,
  `skill_buff` varchar(500) NOT NULL DEFAULT '',
  `expire_time` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance_id` (alliance_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

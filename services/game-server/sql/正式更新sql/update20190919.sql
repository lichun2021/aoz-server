CREATE TABLE `kingdom_info_merge` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `king_id` bigint(20) NOT NULL,
  `king_time` int(11) DEFAULT '0',
  `merge_server_id` int(11) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


ALTER TABLE `user_info` 
ADD COLUMN `merge_from_server` INT(11) NULL DEFAULT 0 AFTER `endless_coin`;

AlTER TABLE `hero_active_skill` 
ADD COLUMN `hero_gid` INT(11) NOT NULL DEFAULT '0' AFTER `level`;

update hero_active_skill as s  set hero_gid = (select gid from hero_info as h where h.id = s.hero_id);

ALTER TABLE `alliance` 
ADD COLUMN `flag_init_time` BIGINT NULL DEFAULT 0 AFTER `init_stage_task`,
ADD COLUMN `flag_next_time` BIGINT NULL DEFAULT 0 AFTER `flag_init_time`;


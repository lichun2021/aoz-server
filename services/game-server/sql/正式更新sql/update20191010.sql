ALTER TABLE `user_info` 
ADD INDEX `jump_server_id` (`jumped_server_id` ASC);

CREATE TABLE `user_first_record` (
  `id` bigint(20) unsigned NOT NULL,
  `state` int(10) unsigned NOT NULL,
  `first_time` bigint(20) unsigned NOT NULL,
  `sand_box` tinyint(1) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


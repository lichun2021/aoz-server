alter table server_valve
    add is_open_attack_flag_city_lv int default 0 null;

CREATE TABLE `activity_server_group_check` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `type_id` int(10) unsigned NOT NULL,
  `time` bigint(20) unsigned NOT NULL,
  `check_name` varchar(45) DEFAULT NULL,
  `server_name` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8;
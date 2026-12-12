CREATE TABLE `server_summon_diff` (
  `diff` int(20) unsigned NOT NULL,
  `min_svr` int(10) unsigned NOT NULL,
  `max_svr` int(10) unsigned NOT NULL,
  PRIMARY KEY (`diff`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

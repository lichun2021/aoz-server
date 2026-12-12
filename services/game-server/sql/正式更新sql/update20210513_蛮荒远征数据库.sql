CREATE TABLE `nppa_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `no_id` int(11) DEFAULT '0',
  `si` varchar(100) DEFAULT '',
  `bt` bigint(20) DEFAULT '0',
  `ot` int(11) DEFAULT '0',
  `ct` int(11) DEFAULT '0',
  `di` varchar(100) DEFAULT '',
  `pi` varchar(38) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8885 DEFAULT CHARSET=utf8;

CREATE TABLE `nppa_pi` (
  `user_id` bigint(20) NOT NULL,
  `name` varchar(45) DEFAULT '',
  `num` varchar(45) DEFAULT '',
  `device_id` varchar(100) DEFAULT '',
  `pi` varchar(38) DEFAULT '',
  `pi_status` int(11) DEFAULT '0',
  `pi_time` int(11) DEFAULT '0',
  `server_id` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `name` (`name`),
  KEY `num` (`num`),
  KEY `pi` (`pi`),
  KEY `pi_status` (`pi_status`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `nppa_server_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=90001 DEFAULT CHARSET=utf8;


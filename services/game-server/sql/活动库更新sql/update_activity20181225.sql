CREATE TABLE `multi_client_ios` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `filter_code` varchar(2000) DEFAULT NULL,
  `server_id` int(10) DEFAULT '0',
  `group_id` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `multi_client` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `filter_code` varchar(2000) DEFAULT NULL,
  `server_id` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `multi_client_computor` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `filter_code` varchar(2000) DEFAULT NULL,
  `server_id` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



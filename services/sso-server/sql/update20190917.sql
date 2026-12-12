ALTER TABLE `server_info` 
ADD COLUMN `merge_server_id` INT(11) NULL DEFAULT 0 AFTER `check_bundle_download`;

CREATE TABLE `server_info_merge` (
  `id` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `merge_alliance_back` (
  `id` bigint(20) NOT NULL,
  `server_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `sid` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `merge_user_back` (
  `id` bigint(20) NOT NULL,
  `server_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `sid` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


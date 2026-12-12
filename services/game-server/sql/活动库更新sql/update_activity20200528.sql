CREATE TABLE `app_channel_sign` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `channel` varchar(100) DEFAULT NULL,
  `sign` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8;

CREATE TABLE `illegal_icon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `icon_id` bigint(20) DEFAULT '0',
  `ret_mojo` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1000 DEFAULT CHARSET=utf8;

INSERT INTO 
	app_channel_sign(channel, sign)
VALUES
	('camel_google_dev','com.camelgames.aoz.debuglz4'),
	('camel_google_dev','com.camelgames.aoz.debug'),
	('camel_ios_dev','com.camelgames.aoz-debuglz4'),
	('camel_ios_dev','com.camelgames.aoz-debug1'),
	('camel_ios','com.camelgames.aoz'),
	('camel_ios','com.camelgames.aozwithlog'),
	('camel_ios_onlineTest','com.camelgames.aozonlinetest'),
	('camel_ios_cn','com.camelgames.aoz.zh'),
	('camel_google','com.camelgames.aoz'),
	('camel_google_onlineTest','com.camelgames.aoz.test'),
	('camel_google_zhaoz','com.ares.zhaoz'),
	('camel_google_zhaoz','com.ares.zhaoz.test');

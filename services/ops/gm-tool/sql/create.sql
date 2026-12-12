
CREATE TABLE `api` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(45) DEFAULT NULL,
  `method` varchar(100) DEFAULT NULL,
  `description` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `gm_log_config` (
  `method` varchar(45) NOT NULL,
  `desc` varchar(45) DEFAULT NULL,
  `color` varchar(45) DEFAULT NULL,
  `need_output` tinyint(4) DEFAULT NULL,
  PRIMARY KEY (`method`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `page` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(45) DEFAULT NULL,
  `category` varchar(45) DEFAULT NULL,
  `clazz` varchar(200) DEFAULT NULL,
  `description` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=111 DEFAULT CHARSET=utf8;

LOCK TABLES `page` WRITE;
/*!40000 ALTER TABLE `page` DISABLE KEYS */;
INSERT INTO `page` VALUES (1,'页面管理','权限管理','view.authorizeview.PageEditView','资源管理,开发人员用'),(2,'api管理','权限管理','view.authorizeview.ApiEditView','api管理'),(3,'用户管理','权限管理','view.authorizeview.UserEditView','用户管理'),(4,'角色管理','权限管理','view.authorizeview.RoleEditView','角色管理'),(100,'活动编辑','活动相关','view.activityview.ActivityView','活动编辑'),(101,'礼包兑换码编辑','gmtool','view.GiftCodeEditView','礼包兑换码编辑'),(102,'系统全服邮件','gmtool','view.SystemMailSendView','系统全服邮件'),(103,'系统指定玩家邮件','gmtool','view.MailSendView','系统指定玩家邮件'),(104,'日志查询','gmtool','view.LogView','日志查询'),(105,'用户查询','gmtool','view.UserInfoQueryView','用户查询'),(106,'冻结账号','gmtool','view.BanUserView','冻结账号'),(107,'支付查询','gmtool','view.PaymentRecordQuery','支付查询'),(108,'支付补单','gmtool','view.PaymentRecordManual','支付补单'),(109,'收入查询','gmtool','view.PaymentQuery','收入查询'),(110,'修改密码','gmtool','view.ChangePasswordView','修改密码');
/*!40000 ALTER TABLE `page` ENABLE KEYS */;
UNLOCK TABLES;

CREATE TABLE `request_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `time_stamp` bigint(20) DEFAULT '0',
  `user_name` char(50) DEFAULT '0',
  `method` char(50) DEFAULT NULL,
  `ip` char(40) DEFAULT '0',
  `input` text,
  `output` text,
  PRIMARY KEY (`id`),
  KEY `time_stamp` (`time_stamp`),
  KEY `user` (`user_name`),
  KEY `method` (`method`)
) ENGINE=MyISAM AUTO_INCREMENT=37 DEFAULT CHARSET=utf8;

CREATE TABLE `role` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8;

CREATE TABLE `role_resource` (
  `role_id` int(11) NOT NULL,
  `resource_id` int(11) NOT NULL,
  `type` int(11) NOT NULL,
  `working_group` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`role_id`,`resource_id`,`type`,`working_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(45) DEFAULT NULL,
  `password` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8;

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'admin','admin1234');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

CREATE TABLE `user_role` (
  `role_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  PRIMARY KEY (`role_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `working_group` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `time` bigint(20) NOT NULL,
  `data` mediumtext NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE `visible_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `type` varchar(45) DEFAULT NULL,
  `config` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8;

CREATE TABLE `channel` (
  `channel_name` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`channel_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE `custom_query_sql` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(45) DEFAULT NULL,
  `category` varchar(45) DEFAULT NULL,
  `sql_str` varchar(5000) DEFAULT NULL,
  `column_str` varchar(200) DEFAULT NULL,
  `condition_str` varchar(500) DEFAULT NULL,
  `server_type` varchar(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8;


CREATE TABLE `query_group` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `time` bigint(20) NOT NULL,
  `data` mediumtext NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8;




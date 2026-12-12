
DROP TABLE IF EXISTS `battlechat_server_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `battlechat_server_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100001 DEFAULT CHARSET=utf8;



DROP TABLE IF EXISTS `battle_chat_comment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `battle_chat_comment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `topic_id` bigint(20) NOT NULL DEFAULT '0',
  `battle_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `war_type` int(10) DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `lan` int(10) DEFAULT '0',
  `name` varchar(100) NOT NULL,
  `system_icon` bigint(20) NOT NULL DEFAULT '0',
  `custom_icon` bigint(20) NOT NULL DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `short_name` varchar(45) DEFAULT NULL,
  `def_text` varchar(5000) DEFAULT '',
  `at_user` varchar(100) NOT NULL,
  `gif` int(10) DEFAULT '0',
  `chat_box` int(11) DEFAULT '0',
  `chat_effect` int(11) DEFAULT '0',
  `title_effect` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `topic_id_normal` (`topic_id`) USING BTREE,
  KEY `battle_id_normal` (`battle_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8;



DROP TABLE IF EXISTS `battle_chat_flag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `battle_chat_flag` (
  `open_flag` int(10) unsigned NOT NULL,
  PRIMARY KEY (`open_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



DROP TABLE IF EXISTS `battle_chat_func`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `battle_chat_func` (
  `server_id` int(10) unsigned NOT NULL,
  `alli_battle` int(10) unsigned NOT NULL,
  `space_war` int(10) unsigned NOT NULL,
  `expedition_war` int(10) unsigned NOT NULL,
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



DROP TABLE IF EXISTS `battle_chat_like`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `battle_chat_like` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `topic_id` bigint(20) NOT NULL DEFAULT '0',
  `battle_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `topic_id_normal` (`topic_id`) USING BTREE,
  KEY `battle_id_normal` (`battle_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;



DROP TABLE IF EXISTS `battle_chat_share`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `battle_chat_share` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender_id` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `mail_data` longtext,
  `send_time` int(11) DEFAULT NULL,
  `data` longtext,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=COMPACT;



DROP TABLE IF EXISTS `battle_chat_tip`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `battle_chat_tip` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `topic_id` bigint(20) NOT NULL DEFAULT '0',
  `battle_id` bigint(20) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `change_time` int(10) DEFAULT '0',
  `change_num` int(10) DEFAULT '0',
  `watched` tinyint(1) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `topic_id_normal` (`topic_id`) USING BTREE,
  KEY `battle_id_normal` (`battle_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=254 DEFAULT CHARSET=utf8;



DROP TABLE IF EXISTS `battle_chat_topic`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `battle_chat_topic` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `battle_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `war_type` int(10) DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `from_svr` int(10) DEFAULT '0',
  `to_svr` int(10) DEFAULT '0',
  `lan` int(10) DEFAULT '0',
  `name` varchar(100) NOT NULL,
  `system_icon` bigint(20) NOT NULL DEFAULT '0',
  `custom_icon` bigint(20) NOT NULL DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `short_name` varchar(45) DEFAULT NULL,
  `def_text` varchar(5000) DEFAULT '',
  `change_time` bigint(20) DEFAULT '0',
  `like_num` int(10) DEFAULT '0',
  `comment_num` int(10) DEFAULT '0',
  `servers` varchar(100) NOT NULL,
  `battle_report` bigint(20) DEFAULT '0',
  `gif` int(10) DEFAULT '0',
  `chat_box` int(11) DEFAULT '0',
  `chat_effect` int(11) DEFAULT '0',
  `title_effect` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `battle_id_normal` (`battle_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`),
  KEY `war_id` (`war_id`),
  KEY `war_type` (`war_type`)
) ENGINE=InnoDB AUTO_INCREMENT=249 DEFAULT CHARSET=utf8;
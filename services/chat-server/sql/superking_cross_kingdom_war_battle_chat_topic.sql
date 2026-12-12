-- MySQL dump 10.13  Distrib 8.0.20, for Win64 (x86_64)
--
-- Host: 106.75.52.178    Database: superking_cross_kingdom_war
-- ------------------------------------------------------
-- Server version	5.6.21ucloudrel1-log

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `battle_chat_topic`
--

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
  PRIMARY KEY (`id`),
  KEY `battle_id_normal` (`battle_id`) USING BTREE,
  KEY `user_id_normal` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`),
  KEY `war_id` (`war_id`),
  KEY `war_type` (`war_type`)
) ENGINE=InnoDB AUTO_INCREMENT=249 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2020-07-20 10:24:02

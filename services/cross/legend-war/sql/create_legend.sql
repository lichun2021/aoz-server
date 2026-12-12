-- MySQL dump 10.14  Distrib 5.5.60-MariaDB, for Linux (x86_64)
--
-- Host: 10.10.27.13    Database: superking_cross_kingdom_war
-- ------------------------------------------------------
-- Server version	5.6.21ucloudrel1-log

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `legend_alli_info`
--

DROP TABLE IF EXISTS `legend_alli_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_alli_info` (
  `id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `short_name` varchar(1000) DEFAULT NULL,
  `language` int(10) DEFAULT NULL,
  `flag` varchar(45) NOT NULL,
  `custom_flag` bigint(20) NOT NULL DEFAULT '0',
  `custom_flag_effect` int(10) NOT NULL DEFAULT '0',
  `power` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL,
  `demolish` tinyint(4) DEFAULT '0',
  `member_count` int(10) DEFAULT '0',
  `dismiss` tinyint(4) DEFAULT '0',
  `familys` varchar(1000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_server_battle_engine_config`
--

DROP TABLE IF EXISTS `legend_server_battle_engine_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_server_battle_engine_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=80101 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_server_config`
--

DROP TABLE IF EXISTS `legend_server_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_server_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=80002 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_server_info`
--

DROP TABLE IF EXISTS `legend_server_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_server_info` (
  `id` int(10) NOT NULL DEFAULT '0',
  `kingdom_alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `kingdom_name` varchar(2000) DEFAULT '',
  `kingdom_flag` int(10) DEFAULT '0',
  `king_id` bigint(20) DEFAULT '0',
  `king_name` varchar(2000) DEFAULT '',
  `king_alli_power` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_server_safe_fight_config`
--

DROP TABLE IF EXISTS `legend_server_safe_fight_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_server_safe_fight_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `safe_fight_api` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=80002 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_user_info`
--

DROP TABLE IF EXISTS `legend_user_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_user_info` (
  `id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `language` int(10) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `sys_icon` bigint(20) NOT NULL DEFAULT '0',
  `cus_icon` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `kingdom_member_gid` int(10) NOT NULL DEFAULT '0',
  `power` bigint(20) NOT NULL DEFAULT '0',
  `city_level` int(10) NOT NULL DEFAULT '0',
  `user_level` int(10) NOT NULL DEFAULT '0',
  `alliance_rank` int(10) NOT NULL DEFAULT '0',
  `tower_level` int(10) NOT NULL DEFAULT '0',
  `city_node_id` bigint(20) DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  `kingdom_helper_gid` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war`
--

DROP TABLE IF EXISTS `legend_war`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` int(10) DEFAULT '0',
  `end_time` int(10) DEFAULT '0',
  `status` int(10) DEFAULT '0',
  `fight1` int(10) DEFAULT '0',
  `fight1_end` int(10) DEFAULT '0',
  `fight2` int(10) DEFAULT '0',
  `fight2_end` int(10) DEFAULT '0',
  `fight3` int(10) DEFAULT '0',
  `fight3_end` int(10) DEFAULT '0',
  `fight4` int(10) DEFAULT '0',
  `fight4_end` int(10) DEFAULT '0',
  `servers` varchar(2000) DEFAULT '',
  `battle_server_id` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6073 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_army`
--

DROP TABLE IF EXISTS `legend_war_army`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_army` (
  `user_id` bigint(20) NOT NULL,
  `soldier_map` varchar(2000) DEFAULT '',
  `wounded_map` varchar(2000) DEFAULT '',
  `puppet_map` varchar(2000) DEFAULT '',
  `war_id` bigint(20) DEFAULT '0',
  `pet_name` varchar(2000) DEFAULT '',
  `pet_gid` int(10) DEFAULT '0',
  `pet_advance_level` int(10) DEFAULT '0',
  `pet_skill` varchar(2000) DEFAULT '',
  `pet_troop_id` bigint(20) DEFAULT '0',
  `city_node_id` bigint(20) DEFAULT '0',
  `shield` tinyint(1) DEFAULT '0',
  `fog` tinyint(1) DEFAULT '0',
  `max_hp` int(10) DEFAULT '0',
  `cur_hp` int(10) DEFAULT '0',
  `buff_map` varchar(5000) DEFAULT '',
  `treatment_map` varchar(2000) DEFAULT '',
  `finish_time` bigint(20) DEFAULT '0',
  `tower_level` int(10) DEFAULT '0',
  PRIMARY KEY (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_battle_log`
--

DROP TABLE IF EXISTS `legend_war_battle_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_battle_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `status` int(10) NOT NULL DEFAULT '0',
  `wound_count` bigint(20) NOT NULL DEFAULT '0',
  `kill_count` bigint(20) NOT NULL DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `status` (`status`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=120 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_buff`
--

DROP TABLE IF EXISTS `legend_war_buff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_buff` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `status` int(10) NOT NULL DEFAULT '0',
  `gid` int(10) NOT NULL DEFAULT '0',
  `level` int(10) NOT NULL DEFAULT '0',
  `count` int(10) NOT NULL DEFAULT '0',
  `expire_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_flag_alliance`
--

DROP TABLE IF EXISTS `legend_war_flag_alliance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_flag_alliance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(10) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `score1` bigint(20) NOT NULL DEFAULT '0',
  `score2` bigint(20) NOT NULL DEFAULT '0',
  `score3` bigint(20) NOT NULL DEFAULT '0',
  `score4` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=74275 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_flag_server`
--

DROP TABLE IF EXISTS `legend_war_flag_server`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_flag_server` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(10) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `score1` bigint(20) NOT NULL DEFAULT '0',
  `score2` bigint(20) NOT NULL DEFAULT '0',
  `score3` bigint(20) NOT NULL DEFAULT '0',
  `score4` bigint(20) NOT NULL DEFAULT '0',
  `active_mail` int(10) DEFAULT '0',
  `score1_mail` int(10) DEFAULT '0',
  `score2_mail` int(10) DEFAULT '0',
  `score3_mail` int(10) DEFAULT '0',
  `score4_mail` int(10) DEFAULT '0',
  `reward_mail` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=29801 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_flag_task`
--

DROP TABLE IF EXISTS `legend_war_flag_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_flag_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `current` bigint(20) NOT NULL DEFAULT '0',
  `status` int(10) NOT NULL DEFAULT '0',
  `max` bigint(20) DEFAULT '0',
  `reward` int(10) NOT NULL DEFAULT '0',
  `mail_tip` int(10) DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `mail_tip` (`mail_tip`),
  KEY `server_id` (`server_id`),
  KEY `status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=11363711 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_flag_user`
--

DROP TABLE IF EXISTS `legend_war_flag_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_flag_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `score1` bigint(20) NOT NULL DEFAULT '0',
  `score2` bigint(20) NOT NULL DEFAULT '0',
  `score3` bigint(20) NOT NULL DEFAULT '0',
  `score4` bigint(20) NOT NULL DEFAULT '0',
  `alliance_id1` bigint(20) DEFAULT '0',
  `alliance_id2` bigint(20) DEFAULT '0',
  `alliance_id3` bigint(20) DEFAULT '0',
  `alliance_id4` bigint(20) DEFAULT '0',
  `coupons1` bigint(20) DEFAULT '0',
  `coupons2` bigint(20) DEFAULT '0',
  `coupons3` bigint(20) DEFAULT '0',
  `coupons4` bigint(20) DEFAULT '0',
  `cur_win1` int(10) DEFAULT '0',
  `max_win1` int(10) DEFAULT '0',
  `cur_win2` int(10) DEFAULT '0',
  `max_win2` int(10) DEFAULT '0',
  `cur_win3` int(10) DEFAULT '0',
  `max_win3` int(10) DEFAULT '0',
  `cur_win4` int(10) DEFAULT '0',
  `max_win4` int(10) DEFAULT '0',
  `win1` int(10) DEFAULT '0',
  `loop1` int(10) DEFAULT '0',
  `win2` int(10) DEFAULT '0',
  `loop2` int(10) DEFAULT '0',
  `win3` int(10) DEFAULT '0',
  `loop3` int(10) DEFAULT '0',
  `win4` int(10) DEFAULT '0',
  `loop4` int(10) DEFAULT '0',
  `join1` tinyint(1) DEFAULT '0',
  `join2` tinyint(1) DEFAULT '0',
  `join3` tinyint(1) DEFAULT '0',
  `join4` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=865453 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_flag_win`
--

DROP TABLE IF EXISTS `legend_war_flag_win`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_flag_win` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attacker` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `status` int(10) NOT NULL DEFAULT '0',
  `defender` bigint(20) NOT NULL DEFAULT '0',
  `time` int(10) NOT NULL DEFAULT '0',
  `loop_num` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `attacker` (`attacker`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `status` (`status`) USING BTREE,
  KEY `defender` (`defender`) USING BTREE,
  KEY `loop_num` (`loop_num`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_item`
--

DROP TABLE IF EXISTS `legend_war_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `status` int(10) NOT NULL DEFAULT '0',
  `gid` int(10) NOT NULL DEFAULT '0',
  `level` int(10) NOT NULL DEFAULT '0',
  `count` int(10) NOT NULL DEFAULT '0',
  `expire_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_kill_recrod`
--

DROP TABLE IF EXISTS `legend_war_kill_recrod`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_kill_recrod` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `war_status` int(11) DEFAULT NULL,
  `atk_map` longtext,
  `def_map` longtext,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `war_status` (`war_status`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_node_act`
--

DROP TABLE IF EXISTS `legend_war_node_act`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_node_act` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) unsigned NOT NULL,
  `gid` int(10) unsigned NOT NULL DEFAULT '0',
  `level` int(10) unsigned NOT NULL DEFAULT '0',
  `hp` double NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `create_time` int(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `node_id` (`node_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=176 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_node_city`
--

DROP TABLE IF EXISTS `legend_war_node_city`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_node_city` (
  `user_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `max_hp` int(10) DEFAULT '0',
  `cur_hp` int(10) DEFAULT '0',
  `shield` bigint(20) DEFAULT '0',
  `fog` bigint(20) DEFAULT '0',
  `city_level` int(10) DEFAULT '0',
  `tower_level` int(10) DEFAULT '0',
  `max_reforcement` int(10) DEFAULT '0',
  `buffs` varchar(2000) DEFAULT '',
  `max_rally_solider` int(10) DEFAULT '0',
  `max_rally_troop` int(10) DEFAULT '0',
  `max_reinforce` int(10) DEFAULT '0',
  `academy_techs` varchar(4000) DEFAULT '',
  `user_techs` varchar(4000) DEFAULT '',
  `equip_techs` varchar(4000) DEFAULT '',
  `badge_techs` varchar(4000) DEFAULT '',
  `magics` varchar(200) DEFAULT '',
  `city_effect` int(10) DEFAULT '0',
  `march_effect` int(10) DEFAULT '0',
  `pet_name` varchar(100) DEFAULT '',
  `pet_gid` int(10) DEFAULT '0',
  `pet_advance_level` int(10) DEFAULT '0',
  `pet_skill` varchar(1000) DEFAULT '',
  `pet_troop_id` bigint(20) DEFAULT '0',
  `artifacts` varchar(250) DEFAULT '',
  `excellent_equips` varchar(250) DEFAULT '',
  `statues` varchar(1000) DEFAULT '',
  `pet_name2` varchar(100) DEFAULT '',
  `pet_gid2` int(10) DEFAULT '0',
  `pet_advance_level2` int(10) DEFAULT '0',
  `pet_skill2` varchar(200) DEFAULT '',
  `pet_troop_id2` bigint(20) DEFAULT '0',
  `city_title` int(11) DEFAULT '0',
  `chat_box` int(11) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_node_npc1`
--

DROP TABLE IF EXISTS `legend_war_node_npc1`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_node_npc1` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `level` int(10) DEFAULT '0',
  `create_time` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `node_id` (`node_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_node_npc9`
--

DROP TABLE IF EXISTS `legend_war_node_npc9`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_node_npc9` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `level` int(10) DEFAULT '0',
  `create_time` int(10) DEFAULT '0',
  `left_count` int(10) DEFAULT '0',
  `shield` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `node_id` (`node_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_pve_log`
--

DROP TABLE IF EXISTS `legend_war_pve_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_pve_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `status` int(10) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `level` int(10) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `left_hp` int(10) DEFAULT '0',
  `death_solider` int(10) DEFAULT '0',
  `wounded_solider` int(10) DEFAULT '0',
  `kill_solider` int(10) DEFAULT '0',
  `survival_solider` int(10) DEFAULT '0',
  `total_power` int(10) DEFAULT '0',
  `lose_power` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `status` (`status`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=58 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_pvp_log`
--

DROP TABLE IF EXISTS `legend_war_pvp_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_pvp_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `status` int(10) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `level` int(10) DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  `attacker` tinyint(1) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `survivals` varchar(3000) DEFAULT '',
  `deaths` varchar(3000) DEFAULT '',
  `wounded` varchar(3000) DEFAULT '',
  `kills` varchar(3000) DEFAULT '',
  `power_lose` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `status` (`status`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=120 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_troop`
--

DROP TABLE IF EXISTS `legend_war_troop`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_troop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `from_node` bigint(20) DEFAULT '0',
  `to_node` bigint(20) DEFAULT '0',
  `rally_node` bigint(20) DEFAULT '0',
  `march_type` int(10) DEFAULT '0',
  `march_status` int(10) DEFAULT '0',
  `resource` varchar(2000) DEFAULT '',
  `start_march_time` bigint(20) DEFAULT '0',
  `march_time` int(11) DEFAULT '0',
  `end_march_time` bigint(20) DEFAULT '0',
  `refresh_farm_time` bigint(20) DEFAULT '0',
  `end_farm_time` bigint(20) DEFAULT '0',
  `end_battle_time` bigint(20) DEFAULT '0',
  `start_rally_time` bigint(20) DEFAULT '0',
  `farm_speed` float DEFAULT '0',
  `res_load` int(11) DEFAULT '0',
  `soldiers` varchar(1000) DEFAULT '',
  `position` float DEFAULT '0',
  `rally_leader` bigint(20) DEFAULT NULL,
  `rally_leader_user` bigint(20) DEFAULT NULL,
  `rally_partners` varchar(2000) DEFAULT NULL,
  `used_stamina` int(11) DEFAULT '0',
  `pet_stamina` int(11) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `march_speed` float DEFAULT '0',
  `march_pve_rate` float DEFAULT '0',
  `pet_battle1` tinyint(4) DEFAULT '0',
  `pet_battle2` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legend_war_user_task`
--

DROP TABLE IF EXISTS `legend_war_user_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `legend_war_user_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(10) NOT NULL DEFAULT '0',
  `current` bigint(20) NOT NULL DEFAULT '0',
  `status` int(10) NOT NULL DEFAULT '0',
  `max` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `mail_activity_monster`
--

DROP TABLE IF EXISTS `mail_activity_monster`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mail_activity_monster` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `sender` bigint(20) unsigned NOT NULL,
  `receiver` bigint(20) unsigned NOT NULL,
  `mail_type` int(10) unsigned NOT NULL,
  `send_time` int(10) unsigned NOT NULL,
  `title` bigint(20) unsigned NOT NULL,
  `content` bigint(20) unsigned NOT NULL,
  `reward` varchar(400) NOT NULL,
  `win` tinyint(3) unsigned NOT NULL,
  `play_back_id` bigint(20) unsigned NOT NULL,
  `death_solider` int(10) unsigned NOT NULL,
  `wounded_solider` int(10) unsigned NOT NULL,
  `kill_solider` int(10) unsigned NOT NULL,
  `survival_solider` int(10) unsigned NOT NULL,
  `total_power` int(10) unsigned NOT NULL,
  `lose_power` int(10) unsigned NOT NULL,
  `loc_gid` int(10) unsigned NOT NULL,
  `loc_x` int(10) unsigned NOT NULL,
  `loc_y` int(10) unsigned NOT NULL,
  `monster_level` int(10) unsigned NOT NULL,
  `dps` bigint(20) unsigned NOT NULL,
  `boss_left_hp` int(10) unsigned NOT NULL,
  `boss_total_hp` int(10) unsigned NOT NULL,
  `damage_persent` int(10) unsigned NOT NULL,
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `mail_pve`
--

DROP TABLE IF EXISTS `mail_pve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mail_pve` (
  `id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `soul` int(5) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `death_solider` int(5) DEFAULT '0',
  `wounded_solider` int(5) DEFAULT '0',
  `kill_solider` int(5) DEFAULT '0',
  `survival_solider` int(5) DEFAULT '0',
  `total_power` int(5) DEFAULT '0',
  `lose_power` int(5) DEFAULT '0',
  `loc_gid` int(5) DEFAULT '0',
  `loc_x` int(5) NOT NULL,
  `loc_y` int(5) NOT NULL,
  `loc_level` int(5) DEFAULT '0',
  `node_loss` int(5) DEFAULT '0',
  `node_left_solider` int(5) DEFAULT '0',
  `first_kill_rewards` varchar(1000) NOT NULL DEFAULT '',
  `ext_rewards` varchar(1000) NOT NULL,
  `visit_success` tinyint(1) NOT NULL DEFAULT '1',
  `user_id` bigint(20) DEFAULT NULL,
  `monster_level` int(5) DEFAULT '0',
  `attackers_tech` varchar(1000) NOT NULL DEFAULT '',
  `xp` int(20) NOT NULL DEFAULT '0',
  `pet_xp` int(11) DEFAULT '-1',
  `pve_chapter_gid` int(10) DEFAULT '0',
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `mail_pvp`
--

DROP TABLE IF EXISTS `mail_pvp`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mail_pvp` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `play_back_id` bigint(20) DEFAULT '0',
  `loc_x` int(5) DEFAULT '0',
  `loc_y` int(5) DEFAULT '0',
  `loc_user` bigint(20) DEFAULT '0',
  `loc_gid` int(5) DEFAULT '0',
  `loc_lvl` int(5) DEFAULT '0',
  `win` tinyint(1) DEFAULT '0',
  `total_res` varchar(1000) DEFAULT NULL,
  `attackers` longtext,
  `defenders` longtext,
  `quick_fight` tinyint(1) DEFAULT '0',
  `guardian_type` int(10) NOT NULL DEFAULT '0',
  `guardian_xp` int(10) NOT NULL DEFAULT '0',
  `show_guardian` tinyint(4) NOT NULL DEFAULT '0',
  `cur_hp` int(10) NOT NULL DEFAULT '0',
  `max_hp` int(10) NOT NULL DEFAULT '0',
  `burn_time` int(10) NOT NULL DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  `loc_alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `loc_alliance_flag` varchar(50) DEFAULT NULL,
  `loc_alliance_short_name` varchar(50) DEFAULT NULL,
  `loc_alliance_full_name` varchar(255) DEFAULT NULL,
  `sos` tinyint(1) DEFAULT '0',
  `pet_xp` int(10) DEFAULT '-1',
  `loc_pvp_user` varchar(2000) DEFAULT '',
  `loc_refugee_loss` int(10) DEFAULT '0',
  `loc_refugee_loss_limit` tinyint(1) DEFAULT '0',
  `loc_refugee_capacity` int(11) DEFAULT '0',
  `loc_refugee_remain` int(11) DEFAULT '0',
  `massacre` tinyint(1) DEFAULT '0',
  `hero_wound_to_death` tinyint(1) DEFAULT '0',
  `massacre_count` int(11) DEFAULT '0',
  `hero_wound_to_survived_count` int(11) DEFAULT '0',
  `hero_dead_to_wound_count` int(11) DEFAULT '0',
  `hero_wound_to_death_count` int(11) DEFAULT '0',
  `slaughter_carnival_id` bigint(20) DEFAULT '0',
  `hero_dead_towound_users` varchar(2000) DEFAULT '',
  `hero_wound_tosurvived_users` varchar(2000) DEFAULT '',
  `zombie_hospital_users` varchar(2000) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `mail_spy_active`
--

DROP TABLE IF EXISTS `mail_spy_active`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mail_spy_active` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `level` int(5) NOT NULL,
  `result` int(5) DEFAULT '1',
  `t_id` bigint(20) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `node_gid` int(11) DEFAULT '0',
  `node_lvl` int(11) DEFAULT '0',
  `total_res` varchar(1000) DEFAULT NULL,
  `uncharge_res` varchar(1000) DEFAULT NULL,
  `w_max` int(5) NOT NULL,
  `w_cur` int(5) NOT NULL,
  `puppet` varchar(1200) DEFAULT '',
  `academy_tech` varchar(3000) DEFAULT '',
  `user_tech` varchar(3000) DEFAULT '',
  `zombie_tech` text,
  `user_equip` varchar(100) DEFAULT '',
  `reinforce_user` text,
  `solider` varchar(1200) DEFAULT NULL,
  `pet` varchar(2000) NOT NULL DEFAULT '',
  `pet_skills` varchar(2000) NOT NULL DEFAULT '',
  `pet_name` varchar(2000) DEFAULT '',
  `target_info` varchar(2000) DEFAULT '',
  `badge_buffs` varchar(1200) DEFAULT '',
  `nodex` int(10) DEFAULT '-1',
  `nodey` int(10) DEFAULT '-1',
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  `magics` varchar(200) DEFAULT '',
  `heros` text,
  `equips` text,
  `defence_tower_tech` varchar(100) DEFAULT '',
  `user_all_tech` text,
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `mail_spy_passive`
--

DROP TABLE IF EXISTS `mail_spy_passive`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mail_spy_passive` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender` bigint(20) NOT NULL,
  `receiver` bigint(20) NOT NULL,
  `mail_type` int(5) NOT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(10) DEFAULT '0',
  `attk_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `attacker_x` int(11) DEFAULT '0',
  `attacker_y` int(11) DEFAULT '0',
  `atk_spy_lvl` int(11) DEFAULT '0',
  `spy_node` int(10) DEFAULT '0',
  `user_id` bigint(20) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT '0',
  `attacker_info` varchar(2000) DEFAULT '',
  `nodex` int(10) DEFAULT '-1',
  `nodey` int(10) DEFAULT '-1',
  `legend_server` int(10) DEFAULT '0',
  `legend_war_id` bigint(20) DEFAULT '0',
  `legend_report_id` bigint(20) DEFAULT '0',
  `legend_battle_server` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

-- Dump completed on 2020-02-06 11:17:16



DROP TABLE IF EXISTS `battle_report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `battle_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` int(11) DEFAULT NULL,
  `end_time` int(11) DEFAULT NULL,
  `node_id` bigint(20) DEFAULT NULL,
  `data` mediumtext,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=23174 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;


ALTER TABLE `mail_pvp` 
ADD COLUMN `legend_server` int(10) DEFAULT '0' AFTER `zombie_hospital_users`,
ADD COLUMN `legend_war_id` bigint(20) DEFAULT '0' AFTER `legend_server`,
ADD COLUMN `legend_report_id` bigint(20) DEFAULT '0' AFTER `legend_war_id`,
ADD COLUMN `legend_battle_server` int(10) DEFAULT '0' AFTER `legend_report_id`,
ADD COLUMN `legend_tip` tinyint(1) DEFAULT '0' AFTER `legend_battle_server`;

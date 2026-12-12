-- MySQL dump 10.13  Distrib 5.1.73, for redhat-linux-gnu (x86_64)
--
-- Host: 10.6.32.249    Database: superking_cross_war
-- ------------------------------------------------------
-- Server version	5.5.28-log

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
-- Table structure for table `alli_battle`
--

DROP TABLE IF EXISTS `alli_battle`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attack_alliance_id` bigint(20) DEFAULT '0',
  `attack_server_id` int(11) DEFAULT '0',
  `defend_alliance_id` bigint(20) DEFAULT '0',
  `defend_server_id` int(11) DEFAULT '0',
  `declare_time` bigint(20) DEFAULT '0',
  `week_start` bigint(20) DEFAULT '0',
  `attack_times` int(11) DEFAULT '0',
  `defend_times` int(11) DEFAULT '0',
  `attack_unique_id` varchar(255) DEFAULT NULL,
  `defend_unique_id` varchar(255) DEFAULT NULL,
  `war_status` int(11) DEFAULT '0',
  `battle_server_id` int(10) NOT NULL DEFAULT '0',
  `map_index` int(11) DEFAULT '0',
  `finish_time` bigint(20) unsigned DEFAULT NULL,
  `end_time` bigint(20) unsigned DEFAULT NULL,
  `win_alliance` bigint(20) unsigned DEFAULT NULL,
  `type` tinyint(3) unsigned DEFAULT NULL,
  `old_attack_score` int(11) DEFAULT '0',
  `new_attack_score` int(11) DEFAULT '0',
  `old_defend_score` int(11) DEFAULT '0',
  `new_defend_score` int(11) DEFAULT '0',
  `is_replay_delete` tinyint(4) DEFAULT '0',
  `last_sync_snap_time` bigint(20) DEFAULT '0',
  `replay_num` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `attack_unique_id_UNIQUE` (`attack_unique_id`),
  UNIQUE KEY `defend_unique_id_UNIQUE` (`defend_unique_id`)
) ENGINE=InnoDB AUTO_INCREMENT=755702 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_barrage`
--

DROP TABLE IF EXISTS `alli_battle_barrage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_barrage` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  `barrage` text,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_best_war`
--

DROP TABLE IF EXISTS `alli_battle_best_war`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_best_war` (
  `war_id` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_cost_item_success`
--

DROP TABLE IF EXISTS `alli_battle_cost_item_success`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_cost_item_success` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` bigint(20) DEFAULT '0',
  `record_id` bigint(20) DEFAULT '0',
  `cost_time` bigint(20) DEFAULT '0',
  `cost` varchar(5000) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT '0',
  `user_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=24177 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_fighter`
--

DROP TABLE IF EXISTS `alli_battle_fighter`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_fighter` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=904 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_live_flag`
--

DROP TABLE IF EXISTS `alli_battle_live_flag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_live_flag` (
  `server_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `language` bigint(20) DEFAULT '0',
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB AUTO_INCREMENT=815 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_match_flag`
--

DROP TABLE IF EXISTS `alli_battle_match_flag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_match_flag` (
  `server_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `match_type` bigint(20) DEFAULT '0',
  PRIMARY KEY (`server_id`)
) ENGINE=InnoDB AUTO_INCREMENT=78942 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_recomment_war`
--

DROP TABLE IF EXISTS `alli_battle_recomment_war`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_recomment_war` (
  `war_id` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_report`
--

DROP TABLE IF EXISTS `alli_battle_report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT '0',
  `start_time` int(11) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `data` longtext,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2912 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_report_result`
--

DROP TABLE IF EXISTS `alli_battle_report_result`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_report_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` varchar(100) DEFAULT NULL,
  `user_id` text,
  `play_back_id` bigint(20) DEFAULT '0',
  `attack` tinyint(4) DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `win` tinyint(4) DEFAULT '0',
  `end_time` int(11) DEFAULT '0',
  `quick_fight` tinyint(4) DEFAULT '0',
  `attackers` text,
  `defenders` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=196 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_request_order`
--

DROP TABLE IF EXISTS `alli_battle_request_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_request_order` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `time` bigint(20) unsigned NOT NULL,
  `server_id` int(10) unsigned NOT NULL,
  `action` int(10) unsigned NOT NULL,
  `state` tinyint(3) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alli_battle_watcher`
--

DROP TABLE IF EXISTS `alli_battle_watcher`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alli_battle_watcher` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `create_time` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alliance_war_battle_log`
--

DROP TABLE IF EXISTS `alliance_war_battle_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alliance_war_battle_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `wound` bigint(20) NOT NULL DEFAULT '0',
  `kill` bigint(20) NOT NULL DEFAULT '0',
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alliance_war_replay`
--

DROP TABLE IF EXISTS `alliance_war_replay`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alliance_war_replay` (
  `war_id` bigint(20) unsigned NOT NULL,
  `start_time` bigint(20) unsigned NOT NULL,
  `finish_time` bigint(20) unsigned NOT NULL,
  `attack_alliance` varchar(400) NOT NULL,
  `defence_alliance` varchar(400) NOT NULL,
  `attack_users` text NOT NULL,
  `defence_users` text NOT NULL,
  `configs` text NOT NULL,
  `nodes` text NOT NULL,
  PRIMARY KEY (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alliance_war_replay_record`
--

DROP TABLE IF EXISTS `alliance_war_replay_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alliance_war_replay_record` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) unsigned NOT NULL,
  `record` varchar(1000) NOT NULL,
  `time` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4656946 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alliance_war_replay_record_bak_test`
--

DROP TABLE IF EXISTS `alliance_war_replay_record_bak_test`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alliance_war_replay_record_bak_test` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) unsigned NOT NULL,
  `record` varchar(200) NOT NULL,
  `time` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=67369 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `alliance_war_snap`
--

DROP TABLE IF EXISTS `alliance_war_snap`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `alliance_war_snap` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_id` bigint(20) DEFAULT NULL,
  `snap_start_time` bigint(20) DEFAULT NULL,
  `snap_end_time` bigint(20) DEFAULT NULL,
  `nodes` text,
  `create_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB AUTO_INCREMENT=162209 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `con_test`
--

DROP TABLE IF EXISTS `con_test`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `con_test` (
  `a` char(1) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cross_alliance`
--

DROP TABLE IF EXISTS `cross_alliance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cross_alliance` (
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
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cross_alliance_ext`
--

DROP TABLE IF EXISTS `cross_alliance_ext`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cross_alliance_ext` (
  `id` bigint(20) NOT NULL,
  `declare_id` bigint(20) DEFAULT '0',
  `score` int(10) NOT NULL DEFAULT '0',
  `start_truce` int(10) NOT NULL DEFAULT '0',
  `change_truce_time` bigint(20) NOT NULL DEFAULT '0',
  `fighted` tinyint(4) DEFAULT '0',
  `lose_count` int(10) DEFAULT '0',
  `win_count` int(10) DEFAULT '0',
  `fighter_count` int(10) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cross_server_config`
--

DROP TABLE IF EXISTS `cross_server_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cross_server_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=50002 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cross_user`
--

DROP TABLE IF EXISTS `cross_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cross_user` (
  `id` bigint(20) NOT NULL,
  `name` varchar(1000) DEFAULT NULL,
  `language` int(10) DEFAULT NULL,
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `sys_icon` bigint(20) NOT NULL DEFAULT '0',
  `cus_icon` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `kingdom_member_gid` int(10) DEFAULT '0',
  `icon_box` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cross_user_army`
--

DROP TABLE IF EXISTS `cross_user_army`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cross_user_army` (
  `user_id` bigint(20) NOT NULL,
  `garrison_soldier` varchar(5000) DEFAULT NULL,
  `wounded_soldier` varchar(5000) DEFAULT NULL,
  `battle_techs` varchar(3000) DEFAULT NULL,
  `current_war_id` bigint(20) NOT NULL DEFAULT '0',
  `current_join_war_id` bigint(20) DEFAULT '0',
  `treatment_soldier` varchar(5000) NOT NULL,
  `finish_time` bigint(20) DEFAULT '0',
  `server_id` int(10) DEFAULT '0',
  `alliance_id` bigint(20) DEFAULT '0',
  `back_home` int(10) DEFAULT '0',
  `pet` int(10) DEFAULT '0',
  `pet_name` varchar(1000) DEFAULT '',
  `magics` varchar(1000) DEFAULT '',
  PRIMARY KEY (`user_id`),
  KEY `current_war_id` (`current_war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cross_user_war`
--

DROP TABLE IF EXISTS `cross_user_war`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cross_user_war` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `war_id` bigint(20) unsigned NOT NULL,
  `killed_soldier_count` varchar(1000) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_war` (`user_id`,`war_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2716 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `game_request_order`
--

DROP TABLE IF EXISTS `game_request_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `game_request_order` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `transaction_id` bigint(20) unsigned NOT NULL,
  `time` bigint(20) unsigned NOT NULL,
  `server_id` int(10) unsigned NOT NULL,
  `action` varchar(45) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `server_trans` (`server_id`,`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `global_battle_field_war`
--

DROP TABLE IF EXISTS `global_battle_field_war`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `global_battle_field_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `war_type` int(10) DEFAULT NULL,
  `left_alliance_id` bigint(20) DEFAULT NULL,
  `right_alliance_id` bigint(20) DEFAULT NULL,
  `create_server_id` int(10) DEFAULT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `finish_time` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=160562 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `item_use_record`
--

DROP TABLE IF EXISTS `item_use_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `item_use_record` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) unsigned NOT NULL,
  `gid` int(10) unsigned NOT NULL,
  `level` int(10) unsigned NOT NULL,
  `count` int(10) unsigned NOT NULL,
  `battle_id` bigint(20) unsigned NOT NULL,
  `ts` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=239420 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `mail_allivs_info`
--

DROP TABLE IF EXISTS `mail_allivs_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mail_allivs_info` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `war_index` int(11) DEFAULT '0',
  `war_group` int(11) DEFAULT '0',
  `max_server` int(11) DEFAULT '0',
  `min_server` int(11) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `mytable`
--

DROP TABLE IF EXISTS `mytable`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mytable` (
  `person` varchar(45) NOT NULL,
  `groupname` int(11) DEFAULT NULL,
  `age` int(11) DEFAULT NULL,
  PRIMARY KEY (`person`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `troop_info`
--

DROP TABLE IF EXISTS `troop_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `troop_info` (
  `user_id` bigint(20) unsigned NOT NULL,
  `soldier` varchar(5000) NOT NULL,
  `from_node_id` bigint(20) unsigned NOT NULL,
  `to_node_id` bigint(20) unsigned NOT NULL,
  `last_stay_node_id` bigint(20) unsigned NOT NULL,
  `troop_status` tinyint(3) unsigned NOT NULL,
  `start_march_time` bigint(20) unsigned NOT NULL,
  `march_time` bigint(20) unsigned NOT NULL,
  `end_march_time` bigint(20) unsigned NOT NULL,
  `war_id` bigint(20) unsigned NOT NULL,
  `march_type` int(10) unsigned NOT NULL,
  `start_position` double NOT NULL,
  `is_valid` tinyint(3) unsigned DEFAULT '0',
  `is_withdraw` tinyint(3) DEFAULT '0',
  `is_retreat` tinyint(3) unsigned DEFAULT '0',
  `troop_type` int(11) DEFAULT '1',
  `buffs` varchar(100) DEFAULT NULL,
  `transfer_node_id` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2019-01-22 15:11:18

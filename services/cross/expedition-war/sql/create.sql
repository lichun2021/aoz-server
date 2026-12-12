
--
-- Table structure for table `expedition_alli_info`
--

DROP TABLE IF EXISTS `expedition_alli_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_alli_info` (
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
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_server_config`
--

DROP TABLE IF EXISTS `expedition_server_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_server_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `extranet_ip` varchar(1000) DEFAULT NULL,
  `extranet_tcp_port` int(11) NOT NULL DEFAULT '0',
  `extranet_http_port` int(11) NOT NULL DEFAULT '0',
  `intranet_ip` varchar(1000) DEFAULT NULL,
  `intranet_port` int(11) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=90001 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_server_info`
--

DROP TABLE IF EXISTS `expedition_server_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_server_info` (
  `id` int(10) NOT NULL DEFAULT '0',
  `kingdom_alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `kingdom_name` varchar(2000) DEFAULT '',
  `kingdom_flag` int(10) DEFAULT '0',
  `king_id` bigint(20) DEFAULT '0',
  `king_name` varchar(2000) DEFAULT '',
  `king_alli_power` bigint(20) DEFAULT '0',
  `short_name` varchar(2000) DEFAULT '',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_server_info_ext`
--

DROP TABLE IF EXISTS `expedition_server_info_ext`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_server_info_ext` (
  `id` int(10) NOT NULL DEFAULT '0',
  `open_expedition` tinyint(1) DEFAULT '0',
  `loop_start_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_star`
--

DROP TABLE IF EXISTS `expedition_star`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_star` (
  `id` int(10) NOT NULL DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `win_server` int(10) DEFAULT '0',
  `star_name` longtext,
  `vertify_name` longtext,
  `win_user` varchar(2000) DEFAULT '',
  `vertify_user` bigint(20) DEFAULT '0',
  `top16` varchar(2000) DEFAULT '',
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_user_info`
--

DROP TABLE IF EXISTS `expedition_user_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_user_info` (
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
  KEY `alliance_id` (`alliance_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war`
--

DROP TABLE IF EXISTS `expedition_war`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `start_time` bigint(20) DEFAULT '0',
  `end_time` bigint(20) DEFAULT '0',
  `war_type` int(10) DEFAULT '0',
  `war_status` int(10) DEFAULT '0',
  `fight1` bigint(20) DEFAULT '0',
  `fight1_end` bigint(20) DEFAULT '0',
  `fight2` bigint(20) DEFAULT '0',
  `fight2_end` bigint(20) DEFAULT '0',
  `fight3` bigint(20) DEFAULT '0',
  `fight3_end` bigint(20) DEFAULT '0',
  `battle_server_id` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `loop_idx` bigint(20) NOT NULL DEFAULT '0',
  `win_server` int(10) DEFAULT '0',
  `create_time` bigint(20) NOT NULL DEFAULT '0',
  `conf_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1201 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_army`
--

DROP TABLE IF EXISTS `expedition_war_army`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_army` (
  `user_id` bigint(20) NOT NULL,
  `war_id` bigint(20) DEFAULT '0',
  `soldier_map` varchar(2000) DEFAULT '',
  `wounded_map` varchar(2000) DEFAULT '',
  `puppet_map` varchar(2000) DEFAULT '',
  `treatment_map` varchar(2000) DEFAULT '',
  `finish_time` bigint(20) DEFAULT '0',
  PRIMARY KEY (`user_id`),
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_battle_log`
--

DROP TABLE IF EXISTS `expedition_war_battle_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_battle_log` (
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
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_bet`
--

DROP TABLE IF EXISTS `expedition_war_bet`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_bet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `loop_idx` bigint(20) NOT NULL DEFAULT '0',
  `war_type` int(10) NOT NULL DEFAULT '0',
  `bet_server` int(10) NOT NULL DEFAULT '0',
  `win_server` int(10) NOT NULL DEFAULT '0',
  `bet_mojo` int(10) NOT NULL DEFAULT '0',
  `ret_mojo` int(10) NOT NULL DEFAULT '0',
  `ret_flag` int(10) NOT NULL DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `order_id` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `win_server` (`win_server`) USING BTREE,
  KEY `ret_flag` (`ret_flag`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_buff`
--

DROP TABLE IF EXISTS `expedition_war_buff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_buff` (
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
-- Table structure for table `expedition_war_flag_alliance`
--

DROP TABLE IF EXISTS `expedition_war_flag_alliance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_flag_alliance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(10) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `score1` bigint(20) NOT NULL DEFAULT '0',
  `score2` bigint(20) NOT NULL DEFAULT '0',
  `score3` bigint(20) NOT NULL DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `loop_idx` bigint(20) NOT NULL DEFAULT '0',
  `war_type` int(10) NOT NULL DEFAULT '0',
  `rank_tip` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `war_alliance` (`war_id`,`alliance_id`),
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `activity_id` (`activity_id`),
  KEY `war_id` (`war_id`),
  KEY `alliance_id` (`alliance_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

--
-- Table structure for table `expedition_war_flag_season`
--

DROP TABLE IF EXISTS `expedition_war_flag_season`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_flag_season` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(10) NOT NULL DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `start_tip` int(10) NOT NULL DEFAULT '0',
  `semi_tip` int(10) NOT NULL DEFAULT '0',
  `final_tip` int(10) NOT NULL DEFAULT '0',
  `top16_tip` int(10) NOT NULL DEFAULT '0',
  `top4_tip` int(10) NOT NULL DEFAULT '0',
  `top1_tip` int(10) NOT NULL DEFAULT '0',
  `season_score` int(10) DEFAULT '0',
  `user_tip` int(10) DEFAULT '0',
  `realm_tip` int(10) DEFAULT '0',
  `realm_score` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `season_idx` (`season_idx`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1237 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_flag_server`
--

DROP TABLE IF EXISTS `expedition_war_flag_server`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_flag_server` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `server_id` int(10) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `score1` bigint(20) NOT NULL DEFAULT '0',
  `score2` bigint(20) NOT NULL DEFAULT '0',
  `score3` bigint(20) NOT NULL DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `loop_idx` bigint(20) NOT NULL DEFAULT '0',
  `war_type` int(10) NOT NULL DEFAULT '0',
  `match_tip` int(10) NOT NULL DEFAULT '0',
  `start_tip` int(10) NOT NULL DEFAULT '0',
  `end_tip` int(10) NOT NULL DEFAULT '0',
  `battle1_tip` int(10) NOT NULL DEFAULT '0',
  `reward1_tip` int(10) NOT NULL DEFAULT '0',
  `battle2_tip` int(10) NOT NULL DEFAULT '0',
  `reward2_tip` int(10) NOT NULL DEFAULT '0',
  `battle3_tip` int(10) NOT NULL DEFAULT '0',
  `reward3_tip` int(10) NOT NULL DEFAULT '0',
  `no_use` tinyint(1) DEFAULT '0',
  `king_tip` int(10) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  `war_score` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `season_idx` (`season_idx`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `activity_id` (`activity_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6406 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_flag_user`
--

DROP TABLE IF EXISTS `expedition_war_flag_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_flag_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `alliance_id` bigint(20) NOT NULL DEFAULT '0',
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `score1` bigint(20) NOT NULL DEFAULT '0',
  `score2` bigint(20) NOT NULL DEFAULT '0',
  `score3` bigint(20) NOT NULL DEFAULT '0',
  `fight1` tinyint(1) DEFAULT '0',
  `fight2` tinyint(1) DEFAULT '0',
  `fight3` tinyint(1) DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `loop_idx` bigint(20) NOT NULL DEFAULT '0',
  `war_type` int(10) NOT NULL DEFAULT '0',
  `join3` tinyint(1) DEFAULT '0',
  `join2` tinyint(1) DEFAULT '0',
  `join1` tinyint(1) DEFAULT '0',
  `activity_id` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `war_user` (`war_id`,`user_id`),
  KEY `season_idx` (`season_idx`) USING BTREE,
  KEY `alliance_id` (`alliance_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `activity_id` (`activity_id`),
  KEY `user_id` (`user_id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

--
-- Table structure for table `expedition_war_kill_recrod`
--

DROP TABLE IF EXISTS `expedition_war_kill_recrod`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_kill_recrod` (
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
-- Table structure for table `expedition_war_node_act`
--

DROP TABLE IF EXISTS `expedition_war_node_act`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_node_act` (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_node_base`
--

DROP TABLE IF EXISTS `expedition_war_node_base`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_node_base` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) unsigned NOT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(10) unsigned NOT NULL DEFAULT '0',
  `level` int(10) unsigned NOT NULL DEFAULT '0',
  `create_time` bigint(20) NOT NULL DEFAULT '0',
  `buff1` int(10) unsigned NOT NULL DEFAULT '0',
  `buff2` int(10) unsigned NOT NULL DEFAULT '0',
  `buff3` int(10) unsigned NOT NULL DEFAULT '0',
  `shield` bigint(20) NOT NULL DEFAULT '0',
  `shield1` bigint(20) DEFAULT '0',
  `shield2` bigint(20) DEFAULT '0',
  `shield3` bigint(20) DEFAULT '0',
  `hold1` int(10) DEFAULT '0',
  `hold2` int(10) DEFAULT '0',
  `hold3` int(10) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `node_id` (`node_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=15887 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_node_city`
--

DROP TABLE IF EXISTS `expedition_war_node_city`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_node_city` (
  `user_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `node_id` bigint(20) DEFAULT '0',
  `max_hp` int(10) DEFAULT '0',
  `cur_hp` int(10) DEFAULT '0',
  `city_level` int(10) DEFAULT '0',
  `tower_level` int(10) DEFAULT '0',
  `max_reinforce` int(10) DEFAULT '0',
  `max_rally_troop` int(10) DEFAULT '0',
  `max_rally_solider` int(10) DEFAULT '0',
  `buffs` varchar(2000) DEFAULT '',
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
  `heros` text,
  `equips` text,
  PRIMARY KEY (`user_id`),
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_node_mine`
--

DROP TABLE IF EXISTS `expedition_war_node_mine`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_node_mine` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) unsigned NOT NULL,
  `war_id` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(10) unsigned NOT NULL DEFAULT '0',
  `level` int(10) unsigned NOT NULL DEFAULT '0',
  `create_time` bigint(20) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `node_id` (`node_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_node_npc1`
--

DROP TABLE IF EXISTS `expedition_war_node_npc1`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_node_npc1` (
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
-- Table structure for table `expedition_war_node_npc9`
--

DROP TABLE IF EXISTS `expedition_war_node_npc9`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_node_npc9` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `node_id` bigint(20) DEFAULT '0',
  `war_id` bigint(20) DEFAULT '0',
  `gid` int(10) DEFAULT '0',
  `level` int(10) DEFAULT '0',
  `create_time` int(10) DEFAULT '0',
  `shield` bigint(20) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `war_id` (`war_id`) USING BTREE,
  KEY `node_id` (`node_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_suit`
--

DROP TABLE IF EXISTS `expedition_war_suit`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_suit` (
  `id` int(10) NOT NULL AUTO_INCREMENT,
  `activity_id` bigint(20) NOT NULL DEFAULT '0',
  `season_idx` bigint(20) NOT NULL DEFAULT '0',
  `gid` int(10) NOT NULL DEFAULT '0',
  `level` int(10) NOT NULL DEFAULT '0',
  `count` int(10) NOT NULL DEFAULT '0',
  `user_id` bigint(20) NOT NULL DEFAULT '0',
  `server_id` int(10) NOT NULL DEFAULT '0',
  `mail_tip` int(10) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `activity_id` (`activity_id`) USING BTREE,
  KEY `season_idx` (`season_idx`) USING BTREE,
  KEY `gid` (`gid`) USING BTREE,
  KEY `level` (`level`) USING BTREE,
  KEY `count` (`count`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `server_id` (`server_id`) USING BTREE,
  KEY `mail_tip` (`mail_tip`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=130 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `expedition_war_troop`
--

DROP TABLE IF EXISTS `expedition_war_troop`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `expedition_war_troop` (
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
  `pet_battle1` tinyint(4) DEFAULT '0',
  `pet_battle2` tinyint(4) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`) USING BTREE,
  KEY `user_id` (`user_id`) USING BTREE,
  KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;



drop table if exists survival_act;
CREATE TABLE `survival_act`
(
    `act_id`         bigint(20) NOT NULL,
    `choose_time`    bigint(20) NOT NULL COMMENT '调时阶段',
    `prepare_time`   bigint(20) NOT NULL COMMENT '准备阶段',
    `fight_time`     bigint(20) NOT NULL COMMENT '战斗阶段',
    `fight_end_time` bigint(20) NOT NULL COMMENT '战斗结束',
    `endview_time`   bigint(20) NOT NULL COMMENT '展示阶段结束',
    `round`          int(11)    DEFAULT NULL COMMENT '第几轮',
    `season`         int(11)    DEFAULT NULL COMMENT '赛季',
    `max_round`      int(11)    DEFAULT NULL COMMENT '最大轮次',
    `init_time`      bigint(20) DEFAULT NULL COMMENT '第一次初始化时间',
    `match_time`     bigint(20) DEFAULT NULL COMMENT '匹配完成时间',
    `act_end_time`   bigint(20) DEFAULT NULL COMMENT '整个活动结束时间',
    PRIMARY KEY (`act_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_act_server;
CREATE TABLE `survival_act_server`
(
    `id`            bigint(20) NOT NULL AUTO_INCREMENT,
    `act_id`        bigint(20)    DEFAULT NULL,
    `server_id`     int(11)       DEFAULT NULL,
    `init_time`     bigint(20)    DEFAULT NULL,
	`update_match_score_time`     bigint(20)    DEFAULT NULL,
    `top_alliances` varchar(1000) DEFAULT NULL COMMENT '排名前四的联盟',
    PRIMARY KEY (`id`),
    UNIQUE KEY `act_server` (`act_id`, `server_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_alli_info;
CREATE TABLE `survival_alli_info`
(
    `id`                   bigint(20)  NOT NULL,
    `name`                 varchar(1000)        DEFAULT NULL,
    `short_name`           varchar(1000)        DEFAULT NULL,
    `language`             int(10)              DEFAULT NULL,
    `flag`                 varchar(45) NOT NULL,
    `custom_flag`          bigint(20)  NOT NULL DEFAULT '0',
    `custom_flag_effect`   int(10)     NOT NULL DEFAULT '0',
    `power`                bigint(20)  NOT NULL DEFAULT '0',
    `server_id`            int(10)     NOT NULL,
    `demolish`             tinyint(4)           DEFAULT '0',
    `member_count`         int(10)              DEFAULT '0',
    `dismiss`              tinyint(4)           DEFAULT '0',
    `families`             varchar(1000)        DEFAULT '',
    `main_city_level`      int(10)              DEFAULT '0',
    `city_skin_effect`     int(10)              DEFAULT '0',
    `server_rank`          int(10)              DEFAULT '0' COMMENT '在本服排行第几',
    `alliance_troop_power` bigint(20)  NOT NULL DEFAULT '0' COMMENT '联盟部队战力',
    `top5_power`           bigint(20)  NOT NULL DEFAULT '0' COMMENT '联盟前5玩家战力',
    `top5_troop_power`     bigint(20)  NOT NULL DEFAULT '0' COMMENT '联盟前5玩家部队战力',
    `match_score`          bigint(20)  NOT NULL DEFAULT '0' COMMENT '匹配分',
	`init_match_score`     bigint(20)  NOT NULL DEFAULT '0' COMMENT '初始匹配分',
    `choose_time`          varchar(1000)        DEFAULT NULL COMMENT '选择参战时间段',
    `selected_time`        tinyint(4)           DEFAULT '0' COMMENT '手动选择参赛时间段',
    `dan_grading`          int(10)              DEFAULT '0' COMMENT '段位分',
	`round_rank_map`       varchar(200)         DEFAULT '' COMMENT '每轮排行,轮数,排行',
    PRIMARY KEY (`id`),
    KEY `server_id` (`server_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_server_info;
CREATE TABLE `survival_server_info`
(
    `id`                  int(10)    NOT NULL DEFAULT '0',
    `kingdom_alliance_id` bigint(20) NOT NULL DEFAULT '0',
    `kingdom_name`        varchar(2000)       DEFAULT '',
    `kingdom_flag`        int(10)             DEFAULT '0',
    `king_id`             bigint(20)          DEFAULT '0',
    `king_name`           varchar(2000)       DEFAULT '',
    `king_alli_power`     bigint(20)          DEFAULT '0',
    `open`                tinyint(4)          DEFAULT '0',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_user_info;
CREATE TABLE `survival_user_info`
(
    `id`                 bigint(20) NOT NULL,
    `name`               varchar(1000)       DEFAULT NULL,
    `language`           int(10)             DEFAULT NULL,
    `alliance_id`        bigint(20) NOT NULL DEFAULT '0',
    `sys_icon`           bigint(20) NOT NULL DEFAULT '0',
    `cus_icon`           bigint(20) NOT NULL DEFAULT '0',
    `server_id`          int(10)    NOT NULL DEFAULT '0',
    `kingdom_member_gid` int(10)    NOT NULL DEFAULT '0',
    `power`              bigint(20) NOT NULL DEFAULT '0',
    `city_level`         int(10)    NOT NULL DEFAULT '0',
    `user_level`         int(10)    NOT NULL DEFAULT '0',
    `alliance_rank`      int(10)    NOT NULL DEFAULT '0',
    `icon_box`           int(10)             DEFAULT '0',
    `kingdom_helper_gid` int(10)    NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `alliance_id` (`alliance_id`) USING BTREE,
    KEY `server_id` (`server_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war;
CREATE TABLE `survival_war`
(
    `id`               bigint(20) NOT NULL AUTO_INCREMENT,
    `start_time`       bigint(20)    DEFAULT '0',
    `end_time`         bigint(20)    DEFAULT '0',
    `finish_time`      bigint(20)    DEFAULT '0',
    `war_status`       int(10)       DEFAULT '0',
    `win_alliance_id`  bigint(20)    DEFAULT '0',
    `battle_server_id` int(10)       DEFAULT '0',
    `activity_id`      int(10)       DEFAULT '0',
    `war_time`         bigint(20)    DEFAULT '0',
    `week_start`       bigint(20)    DEFAULT '0',
    `map_idx`          int(10)       DEFAULT '0',
	`max_round`        int(10)       DEFAULT '0',
    `round`            int(10)       DEFAULT '0',
    `group_`           int(10)       DEFAULT '0',
    `alliances`        varchar(2000) DEFAULT '',
    PRIMARY KEY (`id`),
    KEY `activity_id` (`activity_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_airdrop;
CREATE TABLE `survival_war_airdrop`
(
    `id`            BIGINT(20) NOT NULL AUTO_INCREMENT,
    `war_id`        BIGINT(20) NOT NULL DEFAULT '0',
    `battle_status` INT(11)    NOT NULL DEFAULT '0',
    `user_id`       BIGINT(20) NOT NULL DEFAULT '0',
    `stage`         INT(11)    NOT NULL DEFAULT '0',
    `gid`           INT(11)    NOT NULL DEFAULT '0',
    `level`         INT(11)    NOT NULL DEFAULT '0',
    `origin_price`  INT(11)    NOT NULL DEFAULT '0',
    `discount`      INT(11)    NOT NULL DEFAULT '0',
    `price`         INT(11)    NOT NULL DEFAULT '0',
    `idx`           INT(11)    NOT NULL DEFAULT '0',
    `status`        INT(11)    NOT NULL DEFAULT '0',
    `effect`        VARCHAR(500)        DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_war_id` (`war_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT ='空投';

drop table if exists survival_war_alli_ladder;
CREATE TABLE `survival_war_alli_ladder`
(
    `id`               BIGINT(20) NOT NULL AUTO_INCREMENT,
    `activity_id`      BIGINT(20) NOT NULL DEFAULT '0',
    `alliance_id`      BIGINT(20) NOT NULL DEFAULT '0',
    `server_id`        INT(11)    NOT NULL DEFAULT '0',
    `before_ladder_xp` INT(11)    NOT NULL DEFAULT '0' COMMENT '加分之前赛季段位分',
    `ladder_xp`        INT(11)    NOT NULL DEFAULT '0' COMMENT '赛季段位分',
    `season_idx`       INT(11)    NOT NULL DEFAULT '0' COMMENT '赛季ID(排行榜索引)',
    `reward_time`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '奖励发放时间',
    PRIMARY KEY (`id`),
    KEY `idx_alliance_id` (`alliance_id`),
    KEY `idx_season_id` (`season_idx`),
    KEY `idx_activity_id` (`activity_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_army;
CREATE TABLE `survival_war_army`
(
    `user_id`                bigint(20) NOT NULL,
    `war_id`                 bigint(20) NOT NULL,
    `alliance_id`            bigint(20) NOT NULL,
    `all_soldier_map`        varchar(2000) DEFAULT '',
    `soldier_map`            varchar(2000) DEFAULT '',
    `wounded_map`            varchar(2000) DEFAULT '',
    `treatment_map`          varchar(2000) DEFAULT '',
    `treat_cur`              int(11)       DEFAULT '0',
    `finish_time`            bigint(20)    DEFAULT '0',
    `tower_level`            int(10)       DEFAULT '0',
	`city_level`             int(10)       DEFAULT '0',
	`leave_war`              int(10)       DEFAULT '0',
    `buffs`                  varchar(2000) DEFAULT '',
    `user_techs`             varchar(2000) DEFAULT '',
    `titan_battle_info`      varchar(1000) DEFAULT '',
    `titan_skin_battle_info` varchar(1000) DEFAULT '',
    `fighter_tech`           varchar(1000) DEFAULT '',
    `fighter_battle_info`    varchar(1000) DEFAULT '',
    `fighter_advance_level`  varchar(1000) DEFAULT '',
    PRIMARY KEY (`user_id`),
    KEY `war_id` (`war_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_buff;
CREATE TABLE `survival_war_buff`
(
    `id`                 bigint(20) NOT NULL AUTO_INCREMENT,
    `user_id`            bigint(20) NOT NULL DEFAULT '0',
    `war_id`             bigint(20) NOT NULL DEFAULT '0',
    `node_id`            bigint(20) NOT NULL DEFAULT '0',
    `alliance_id`        bigint(20) NOT NULL DEFAULT '0',
    `gid`                int(10)    NOT NULL DEFAULT '0',
    `level`              int(10)    NOT NULL DEFAULT '0',
    `count`              int(10)    NOT NULL DEFAULT '0',
    `expire_time`        bigint(20)          DEFAULT '0',
    `from_user_name`     varchar(100)        DEFAULT NULL,
    `from_alliance_name` varchar(100)        DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `node_id` (`node_id`),
    KEY `war_id` (`war_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_fighter;
CREATE TABLE `survival_war_fighter`
(
    `id`              BIGINT(20) NOT NULL AUTO_INCREMENT,
    `game_fighter_id` BIGINT(20) NOT NULL DEFAULT '0',
    `user_id`         BIGINT(20) NOT NULL DEFAULT '0',
    `number`          INT(11)    NOT NULL DEFAULT '0',
    `name`            VARCHAR(100)        DEFAULT NULL,
    `gid`             INT(11)    NOT NULL DEFAULT '0',
    `level`           INT(11)    NOT NULL DEFAULT '0',
    `advance`         INT(11)    NOT NULL DEFAULT '0',
    `advance_num`     INT(11)    NOT NULL DEFAULT '0',
    `troop_id`        BIGINT(20) NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT ='战机';

drop table if exists survival_war_fighter_skill;
CREATE TABLE `survival_war_fighter_skill`
(
    `id`      BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT(20) NOT NULL DEFAULT '0',
    `gid`     INT(11)    NOT NULL DEFAULT '0',
    `level`   INT(11)    NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT ='战机技能';

drop table if exists survival_war_flag_alliance;
CREATE TABLE `survival_war_flag_alliance`
(
    `id`             BIGINT(20) NOT NULL AUTO_INCREMENT,
    `war_id`         INT(11)    NOT NULL DEFAULT '0' COMMENT '排行榜索引',
    `alliance_id`    BIGINT(20) NOT NULL DEFAULT '0',
    `activity_id`    BIGINT(20) NOT NULL DEFAULT '0',
    `server_id`      INT(11)    NOT NULL DEFAULT '0',
    `season_id`      INT(11)    NOT NULL DEFAULT '0' COMMENT '赛季ID',
    `round_id`       INT(11)    NOT NULL DEFAULT '0' COMMENT '轮次ID',
    `group_id`       INT(11)    NOT NULL DEFAULT '0' COMMENT '匹配分组',
    `terri_score`    BIGINT(20) NOT NULL DEFAULT '0' COMMENT '据点积分',
    `terr_list`      VARCHAR(2000)       DEFAULT '',
    `first_score`    BIGINT(20) NOT NULL DEFAULT '0',
    `time_point`     BIGINT(20) NOT NULL DEFAULT '0' COMMENT '最后时刻据点积分',
    `goal`           BIGINT(20) NOT NULL DEFAULT '0',
    `start_time`     BIGINT(20) NOT NULL DEFAULT '0',
    `pre_fight_mail` INT(11)    NOT NULL DEFAULT '0',
    `fight_mail`     INT(11)    NOT NULL DEFAULT '0',
    `rank_mail`      INT(11)    NOT NULL DEFAULT '0',
    `ladder_rank`    INT(11)    NOT NULL DEFAULT '0' COMMENT '段位',
    `ladder_xp`      INT(11)    NOT NULL DEFAULT '0' COMMENT '段位分',
	`match_mail`      INT(11)   NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_alliance_id` (`alliance_id`),
    KEY `idx_server_id` (`server_id`),
    KEY `idx_war_id` (`war_id`),
    KEY `idx_activity_id` (`activity_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_flag_task;
CREATE TABLE `survival_war_flag_task`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
    `war_id`      BIGINT(20) NOT NULL DEFAULT '0',
    `user_id`     BIGINT(20) NOT NULL DEFAULT '0',
    `server_id`   INT(10)    NOT NULL DEFAULT '0',
    `cur`         BIGINT(20) NOT NULL DEFAULT '0' COMMENT '当前值',
    `max`         BIGINT(20) NOT NULL DEFAULT '0' COMMENT '配置最大值',
    `task_status` INT(10)    NOT NULL DEFAULT '0' COMMENT '状态',
    `date_id`     INT(10)    NOT NULL DEFAULT '0',
    `city_lvl`    INT(11)    NOT NULL DEFAULT '0',
    `round_id`    INT(11)    NOT NULL DEFAULT '0' COMMENT '轮次',
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`),
    KEY `server_id` (`server_id`),
    KEY `war_id` (`war_id`),
    KEY `date_id` (`date_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT ='累计宝箱';

drop table if exists survival_war_flag_user;
CREATE TABLE `survival_war_flag_user`
(
    `id`            bigint(20) NOT NULL AUTO_INCREMENT,
    `war_id`        int(11)    NOT NULL DEFAULT '0' COMMENT '排行榜索引',
    `user_id`       bigint(20) NOT NULL DEFAULT '0',
    `alliance_id`   int(20)    NOT NULL DEFAULT '0' COMMENT '联盟',
    `server_id`     int(11)    NOT NULL DEFAULT '0',
    `season_id`     int(11)    NOT NULL DEFAULT '0' COMMENT '赛季ID',
    `round_id`      int(11)    NOT NULL DEFAULT '0' COMMENT '轮次ID',
    `goal`          int(11)    NOT NULL DEFAULT '0' COMMENT '战场积分',
    `ladder_xp`     int(11)    NOT NULL DEFAULT '0',
    `inspire_score` int(11)    NOT NULL DEFAULT '0',
    `item_score`    int(11)             DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_server_id` (`server_id`),
    KEY `idx_war_id` (`war_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_inspire;
CREATE TABLE `survival_war_inspire`
(
    `id`                bigint(20) NOT NULL AUTO_INCREMENT,
    `act_id`            bigint(20) NOT NULL,
    `war_id`            bigint(20) NOT NULL,
    `round_id`          int(11)    NOT NULL,
    `alli_id`           bigint(20) NOT NULL,
    `last_inspire_time` int(11)       DEFAULT NULL,
    `inspire_count`     int(11)       DEFAULT NULL,
    `user_inspre_log`   varchar(2000) DEFAULT '',
    PRIMARY KEY (`id`),
    UNIQUE KEY `alliance_war` (`alli_id`, `war_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_map_node_log;
CREATE TABLE `survival_war_map_node_log`
(
    `id`            BIGINT(20) NOT NULL AUTO_INCREMENT,
    `date_id`       INT(11)    NOT NULL DEFAULT '0',
    `activity_id`   BIGINT(20) NOT NULL DEFAULT '0',
    `round_id`      INT(11)    NOT NULL DEFAULT '0' COMMENT '轮次ID',
    `match_id`      INT(11)    NOT NULL DEFAULT '0' COMMENT '场次ID',
    `war_id`        BIGINT(20) NOT NULL DEFAULT '0',
    `node_id`       BIGINT(20) NOT NULL DEFAULT '0' COMMENT '节点ID',
    `battle_times`  BIGINT(20) NOT NULL DEFAULT '0' COMMENT '发生战斗的次数',
    `soldier_count` BIGINT(20) NOT NULL DEFAULT '0' COMMENT '士兵单位数',
    PRIMARY KEY (`id`),
    KEY `date_id` (`date_id`) USING BTREE,
    KEY `activity_id` (`activity_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8 COMMENT='地格道具打点数据';

drop table if exists survival_war_node_base;
CREATE TABLE `survival_war_node_base`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT,
    `war_id`      bigint(20) DEFAULT NULL,
    `node_id`     int(11)    DEFAULT NULL,
    `alliance_id` bigint(20) DEFAULT '0',
    `type`        int(11)    DEFAULT NULL,
    `first_score` bigint(20) DEFAULT NULL,
    `time_point`  bigint(20) DEFAULT NULL,
    `level`       int(11)    DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `war_node` (`war_id`, `node_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_node_monster;
CREATE TABLE `survival_war_node_monster`
(
    `id`              bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增从1000开始，乘以负数的时候要小于-4',
    `war_id`          bigint(20)    DEFAULT NULL,
    `node_id`         int(11)       DEFAULT NULL,
    `gid`             int(11)       DEFAULT NULL,
    `ori_soldier_map` varchar(2000) DEFAULT NULL,
    `soldier_map`     varchar(2000) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `war_node` (`war_id`, `node_id`)
) ENGINE = InnoDB AUTO_INCREMENT=1000 DEFAULT CHARSET = utf8;

drop table if exists survival_war_replay;
CREATE TABLE `survival_war_replay`
(
    `id`           bigint(20) NOT NULL AUTO_INCREMENT,
    `war_id`       bigint(20) DEFAULT NULL,
    `event_time`   bigint(20) DEFAULT NULL,
    `event_type`   int(5)     NOT NULL,
    `event_detail` longtext,
    PRIMARY KEY (`id`),
    KEY `war_id` (`war_id`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8 ROW_FORMAT = DYNAMIC;

drop table if exists survival_war_state;
CREATE TABLE `survival_war_state`
(
    `id`               BIGINT(20) NOT NULL AUTO_INCREMENT,
    `activity_id`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `server_id`        INT(11)    NOT NULL DEFAULT '0' COMMENT '服务器ID',
    `pay_stage_reward` VARCHAR(100)        DEFAULT NULL COMMENT '已发放的轮次ID',
    PRIMARY KEY (`id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8;

drop table if exists survival_war_titan;
CREATE TABLE `survival_war_titan`
(
    `id`            BIGINT(20) NOT NULL AUTO_INCREMENT,
    `user_id`       BIGINT(20) NOT NULL DEFAULT '0',
    `type`          INT(11)    NOT NULL DEFAULT '0',
    `name`          VARCHAR(100)        DEFAULT NULL,
    `gid`           INT(11)    NOT NULL DEFAULT '0',
    `advance_level` INT(11)    NOT NULL DEFAULT '0',
    `troop_id`      BIGINT(20) NOT NULL DEFAULT '0',
    `skills`        VARCHAR(500)        DEFAULT NULL,
    `wear_skin`     INT(11)    NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT ='泰坦';

drop table if exists survival_war_troop;
CREATE TABLE `survival_war_troop`
(
    `id`                bigint(20) NOT NULL AUTO_INCREMENT,
    `user_id`           bigint(20)    DEFAULT '0',
    `from_node`         bigint(20)    DEFAULT '0',
    `to_node`           bigint(20)    DEFAULT '0',
    `rally_node`        bigint(20)    DEFAULT '0',
    `march_type`        int(10)       DEFAULT '0',
    `march_status`      int(10)       DEFAULT '0',
    `resource`          varchar(2000) DEFAULT '',
    `start_march_time`  bigint(20)    DEFAULT '0',
    `march_time`        int(11)       DEFAULT '0',
    `end_march_time`    bigint(20)    DEFAULT '0',
    `refresh_farm_time` bigint(20)    DEFAULT '0',
    `end_farm_time`     bigint(20)    DEFAULT '0',
    `end_battle_time`   bigint(20)    DEFAULT '0',
    `start_rally_time`  bigint(20)    DEFAULT '0',
    `farm_speed`        float         DEFAULT '0',
    `res_load`          int(11)       DEFAULT '0',
    `soldiers`          varchar(2000) DEFAULT NULL,
    `fighter_id`        bigint(20)    DEFAULT '0',
    `position`          float         DEFAULT '0',
    `rally_leader`      bigint(20)    DEFAULT NULL,
    `rally_leader_user` bigint(20)    DEFAULT NULL,
    `rally_partners`    varchar(2000) DEFAULT NULL,
    `used_stamina`      int(11)       DEFAULT '0',
    `pet_stamina`       int(11)       DEFAULT '0',
    `war_id`            bigint(20)    DEFAULT '0',
    `march_speed`       float         DEFAULT '0',
    `march_pve_rate`    float         DEFAULT '0',
    `expire_time`       int(11)       DEFAULT '0',
    `status`            int(11)       DEFAULT '0',
    `path_nodes`        varchar(5000) DEFAULT NULL,
    `item_gids`         varchar(1000) DEFAULT NULL,
    `power`             int(11)       DEFAULT '0',
    `troop_power_limit` int(11)       DEFAULT '0',
    `replay_uuid`       varchar(100)  DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `id_UNIQUE` (`id`),
    KEY `user_id` (`user_id`),
    KEY `war_id` (`war_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_user_ladder;
CREATE TABLE `survival_war_user_ladder`
(
    `id`               BIGINT(20) NOT NULL AUTO_INCREMENT,
    `activity_id`      BIGINT(20) NOT NULL DEFAULT '0',
    `alliance_id`      BIGINT(20) NOT NULL DEFAULT '0',
    `server_id`        INT(11)    NOT NULL DEFAULT '0',
    `user_id`          BIGINT(20) NOT NULL DEFAULT '0',
    `before_ladder_xp` INT(11)    NOT NULL DEFAULT '0' COMMENT '加分之前赛季段位分',
    `ladder_xp`        INT(11)    NOT NULL DEFAULT '0' COMMENT '赛季段位分',
    `season_idx`       INT(11)    NOT NULL DEFAULT '0' COMMENT '赛季ID(排行榜索引)',
    `reward_time`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '奖励发放时间',
    PRIMARY KEY (`id`),
    KEY `idx_season_id` (`season_idx`),
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8;

drop table if exists survival_war_alliance_record;
CREATE TABLE `survival_war_alliance_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL,
  `activity_id` bigint(20) DEFAULT NULL,
  `season_id` int(11) DEFAULT NULL,
  `round_id` int(11) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `rank` int(11) DEFAULT NULL,
  `start_time` bigint(20) DEFAULT NULL,
  `ladder_xp` int(11) DEFAULT NULL,
  `score` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `alliance` (`alliance_id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

drop table if exists survival_war_user_record;
CREATE TABLE `survival_war_user_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `alliance_id` bigint(20) DEFAULT NULL,
  `season_id` int(11) DEFAULT NULL,
  `round_id` int(11) DEFAULT NULL,
  `war_id` bigint(20) DEFAULT NULL,
  `rank` int(11) DEFAULT NULL,
  `ladder_xp` int(11) DEFAULT NULL,
  `score` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_alliance` (`user_id`,`alliance_id`),
  KEY `war_id` (`war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

drop table if exists survival_act_state;
CREATE TABLE `survival_act_state`
(
    `id`               BIGINT(20) NOT NULL AUTO_INCREMENT,
    `activity_id`      BIGINT(20) NOT NULL DEFAULT '0' COMMENT '活动ID',
    `server_id`        INT(11)    NOT NULL DEFAULT '0' COMMENT '服务器ID',
    `pay_stage_reward` VARCHAR(100)        DEFAULT NULL COMMENT '已发放的轮次ID',
    PRIMARY KEY (`id`),
    KEY `idx_act_id` (`activity_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8;

ALTER TABLE `survival_alli_info`
    ADD COLUMN `server_open_time` INT(11)      NULL AFTER `dan_grading`,
    ADD COLUMN `round_war`        VARCHAR(200) NULL COMMENT '每轮对应的war' AFTER `round_rank_map`;

ALTER TABLE `survival_war_user_ladder` 
ADD COLUMN `goal` INT(11) DEFAULT '0',
ADD COLUMN `inspire_score` INT(11) DEFAULT '0',
ADD COLUMN `item_score` INT(11) DEFAULT '0',
ADD COLUMN `airdrop_score` INT(11) DEFAULT '0';

ALTER TABLE `survival_war_flag_user` 
ADD COLUMN `airdrop_score` INT(11) DEFAULT '0';
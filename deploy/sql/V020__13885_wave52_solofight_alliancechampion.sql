-- ============================================================================
-- AOZ 1.3.885 Phase 5 Wave 5.2 Migration (V020)
-- Modules (2 high-interaction PVP tournament activities, single-server closed loop):
--   1. 3077 SoloFight / LordWar (领主争霸, 17 RPCs: 970500-970519):
--        doomsday_game1.user_lord_war
--   2. 3095 AllianceChampion / LeagueWar (联盟争霸赛, 23 RPCs: 971500-971525):
--        doomsday_game1.user_alliance_champion
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. 3077 SoloFight / LordWar (领主争霸, 17 RPCs: 970500-970519)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_lord_war` (
    `user_id`                BIGINT        NOT NULL,
    `act_id`                 BIGINT        NOT NULL DEFAULT 3077001,
    `status`                 TINYINT       NOT NULL DEFAULT 4       COMMENT '0=Qualifier,1=Top64,2=Top32,3=Top16,4=Top8,5=Top4,6=Final,7=Champion (client adds +1)',
    `signed_up`              TINYINT(1)    NOT NULL DEFAULT 1       COMMENT '0=not signed up, 1=signed up',
    `user_status`            TINYINT       NOT NULL DEFAULT 0       COMMENT 'u_s: 0=PVE trial in progress, 1=PVE trial passed',
    `group_type`             TINYINT       NOT NULL DEFAULT 1       COMMENT 'g_t: 1=Crown group, 2=Gold group',
    `win_count`              INT           NOT NULL DEFAULT 2       COMMENT 'PVP tournament wins',
    `rank_score`             BIGINT        NOT NULL DEFAULT 1850    COMMENT 'LordWar rank score for leaderboard',
    `cur_pve_layer`          INT           NOT NULL DEFAULT 1       COMMENT 'c_p_l: current PVE trial layer (1..6)',
    `max_layer`              INT           NOT NULL DEFAULT 6       COMMENT 'm_l: total PVE enemy+boss layers',
    `fighter_id`             BIGINT        NOT NULL DEFAULT 0       COMMENT 'Selected warplane fighter id',
    `all_soldiers_json`      VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"warriorGid":count} initial mirror army',
    `cur_soldiers_json`      VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"warriorGid":count} surviving mirror army',
    `pve_layers_json`        MEDIUMTEXT                             COMMENT 'JSON array of PVE layer states (enemy/rest/boss)',
    `pve_buffs_json`         VARCHAR(1024) NOT NULL DEFAULT '[]'    COMMENT 'JSON array of acquired LordWarBuffConf ids',
    `pve_history_json`       MEDIUMTEXT                             COMMENT 'JSON array of PVE battle report entries (max 20)',
    `cheat_buy_num`          INT           NOT NULL DEFAULT 0       COMMENT 'c_n: TrialKey daily bought count',
    `bet_matchup_id`         BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bet matchup id (0=none)',
    `bet_user_id`            BIGINT        NOT NULL DEFAULT 0       COMMENT 'b_u_i: bet target user id (0=none)',
    `bet_mojo`               INT           NOT NULL DEFAULT 0       COMMENT 'mojo: 0=unbet, >0=bet amount',
    `bp_exp`                 INT           NOT NULL DEFAULT 250     COMMENT 'BattlePass cumulative exp',
    `bp_unlocked`            TINYINT(1)    NOT NULL DEFAULT 1       COMMENT 'buy: 1=high BP tier unlocked',
    `bp_claimed_mask`        BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed BP levels (bit level-1)',
    `bp_task_progress_json`  VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"taskId":progress}',
    `bp_task_claimed_mask`   INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed BP task ids',
    `bp_gacha_left`          INT           NOT NULL DEFAULT 2       COMMENT 'g_r_c: remaining max-level BP gacha draws',
    `level_claimed_mask`     INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed LordWarLevelReward tiers',
    `tech_tip_ack`           TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'Tech change tip acknowledged flag',
    `item_bag_json`          VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'Fallback internal SoloFight item bag',
    `daily_pop_shown`        TINYINT(1)    NOT NULL DEFAULT 1       COMMENT '1=daily result popup already shown',
    `updated_at`             TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_ulw_score` (`act_id`, `rank_score`),
    KEY `idx_ulw_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 3095 AllianceChampion / LeagueWar (联盟争霸赛, 23 RPCs: 971500-971525)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_alliance_champion` (
    `user_id`                  BIGINT        NOT NULL,
    `act_id`                   BIGINT        NOT NULL DEFAULT 3095001,
    `alliance_id`              BIGINT        NOT NULL DEFAULT 0       COMMENT 'Snapshot of user alliance id (0=solo fallback)',
    `status`                   TINYINT       NOT NULL DEFAULT 4       COMMENT 'AllianceChampionStage: 0=Ready,1=Group1,2=Group2,3=Star1,4=Star2,5=Star3,6=Star4,7=Display',
    `eligibility`              TINYINT(1)    NOT NULL DEFAULT 1       COMMENT 'elg: 0=ineligible, 1=eligible',
    `group_rank`               INT           NOT NULL DEFAULT 1       COMMENT 'g_a_r: group stage rank',
    `group_win_count`          INT           NOT NULL DEFAULT 3       COMMENT 'w_c: group stage win count',
    `star_num`                 INT           NOT NULL DEFAULT 4       COMMENT 's_n: star stage current stars',
    `alli_buff_point`          INT           NOT NULL DEFAULT 45      COMMENT 'a_t_s: alliance recharge buff score',
    `personal_recharge_score`  INT           NOT NULL DEFAULT 600     COMMENT 'p_s: personal cumulative recharge score',
    `recharge_claimed_mask`    INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed recharge reward tiers',
    `soldier_buff_level`       INT           NOT NULL DEFAULT 0       COMMENT 'lvl: special training level (0..20)',
    `soldier_buffs_json`       VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"effectGid":value} cumulative soldier buffs',
    `fighter_id`               BIGINT        NOT NULL DEFAULT 0       COMMENT 'Selected warplane fighter id',
    `fighter_adv_level`        INT           NOT NULL DEFAULT 0       COMMENT 'Warplane advance level',
    `fighter_adv_num`          INT           NOT NULL DEFAULT 0       COMMENT 'Warplane advance num',
    `soldiers_json`            VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"warriorGid":count} deployed mirror troops',
    `lineup_json`              MEDIUMTEXT                             COMMENT 'JSON array of 3-lane & idle alliance member deployments',
    `item_bag_json`            VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"itemGid":count} internal 637534210..637534214 bag',
    `item_used_count_json`     VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"itemGid":usedCount} per-round item use tracking (i_n)',
    `coins`                    INT           NOT NULL DEFAULT 500     COMMENT 'Internal AllianceChampion coin fallback balance (67240505)',
    `bet_matchup_id`           BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bet matchup id (0=none)',
    `bet_alli_id`              BIGINT        NOT NULL DEFAULT 0       COMMENT 'b_a_i: bet target alliance id (0=none)',
    `bet_mojo`                 INT           NOT NULL DEFAULT 0       COMMENT 'mojo: 0=unbet, >0=bet amount',
    `bp_exp`                   INT           NOT NULL DEFAULT 250     COMMENT 'BattlePass cumulative exp',
    `bp_unlocked`              TINYINT(1)    NOT NULL DEFAULT 1       COMMENT 'buy: 1=high BP tier unlocked',
    `bp_claimed_mask`          BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed BP levels',
    `bp_task_progress_json`    VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"taskId":progress}',
    `bp_task_claimed_mask`     INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed BP task ids',
    `bp_gacha_left`            INT           NOT NULL DEFAULT 2       COMMENT 'g_r_c: remaining max-level BP gacha draws',
    `last_call_ally_time`      BIGINT        NOT NULL DEFAULT 0       COMMENT 'Last LeagueWarCallAlly timestamp (seconds)',
    `updated_at`               TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_uac_star` (`act_id`, `star_num`, `alli_buff_point`),
    KEY `idx_uac_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES (
    'V020',
    'AOZ 1.3.885 Phase 5 Wave 5.2: SoloFight/LordWar (3077, 17 RPCs) & AllianceChampion/LeagueWar (3095, 23 RPCs)'
);

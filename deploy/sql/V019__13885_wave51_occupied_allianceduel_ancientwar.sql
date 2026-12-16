-- ============================================================================
-- AOZ 1.3.885 Phase 5 Wave 5.1 Migration (V019)
-- Modules (3 cross-server / GVG activities with full single-server closed loop):
--   1. 3085 AllianceDuel (联盟对决, RPC 971150-971163):
--        doomsday_game1.user_alliance_duel
--   2. 3057 OccupiedWar (地格争夺, missing RPC 930145/930169/930174 + full state machine):
--        doomsday_game1.user_occupied_war
--   3. 3071 CarnivalAncientWar (远古大陆狂欢, RPC 500002-500034):
--        doomsday_game1.user_carnival_ancient_war
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. 3085 AllianceDuel (联盟对决, RPC 971150/971151/971152/971153/971155/971159/971160/971161/971162/971163)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_alliance_duel` (
    `user_id`                  BIGINT        NOT NULL,
    `act_id`                   BIGINT        NOT NULL DEFAULT 3085001,
    `alliance_id`              BIGINT        NOT NULL DEFAULT 0       COMMENT 'Snapshot of user alliance id (0=solo fallback)',
    `current_day`              INT           NOT NULL DEFAULT 1       COMMENT '1..6=theme days, 7=cross-server war day, 0=weekly settlement show stage',
    `user_score`               BIGINT        NOT NULL DEFAULT 0       COMMENT 'Cumulative weekly personal score',
    `alliance_score`           BIGINT        NOT NULL DEFAULT 0       COMMENT 'Cumulative weekly alliance score',
    `enemy_alliance_id`        BIGINT        NOT NULL DEFAULT 990001  COMMENT 'Simulated single-server rival alliance id',
    `enemy_alliance_name`      VARCHAR(64)   NOT NULL DEFAULT 'Iron Vanguard',
    `enemy_alliance_short`     VARCHAR(16)   NOT NULL DEFAULT 'IVG',
    `enemy_server_id`          INT           NOT NULL DEFAULT 9002    COMMENT 'Simulated rival server id',
    `enemy_score`              BIGINT        NOT NULL DEFAULT 12000   COMMENT 'Cumulative simulated rival alliance score',
    `day_scores_json`          VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'JSON map: {"1":userDayScore,...,"7":userDayScore}',
    `day_alliance_scores_json` VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'JSON map: {"1":alliDayScore,...,"7":alliDayScore}',
    `day_enemy_scores_json`    VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'JSON map: {"1":enemyDayScore,...,"7":enemyDayScore}',
    `day_winners_json`         VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'JSON map: {"1":winnerAllianceId,...,"7":winnerAllianceId}',
    `day_box_masks_json`       VARCHAR(512)  NOT NULL DEFAULT '{}'    COMMENT 'JSON map: {"1":9bitClaimMask,...,"7":9bitClaimMask}',
    `last_milestone_score`     BIGINT        NOT NULL DEFAULT 0       COMMENT 'Previous score snapshot for UpdateMilestone (971163) toast diff',
    `cross_joined`             TINYINT(1)    NOT NULL DEFAULT 0       COMMENT '0=home server, 1=crossed to rival server via ADWarCrossJoin',
    `cross_x`                  INT           NOT NULL DEFAULT 520     COMMENT 'Cross-server move castle X',
    `cross_y`                  INT           NOT NULL DEFAULT 520     COMMENT 'Cross-server move castle Y',
    `cross_server_id`          INT           NOT NULL DEFAULT 9002    COMMENT 'Target cross server id',
    `free_move_time`           BIGINT        NOT NULL DEFAULT 0       COMMENT 'Last free move timestamp (seconds)',
    `wound_json`               VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map: {"warriorGid":count} wounded in AD hospital',
    `cure_json`                VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map: {"warriorGid":count} curing in AD hospital',
    `cure_finish_time`         BIGINT        NOT NULL DEFAULT 0       COMMENT 'AD hospital cure finish timestamp (seconds, 0=idle)',
    `week_reward_claimed`      TINYINT(1)    NOT NULL DEFAULT 0       COMMENT '0=unclaimed, 1=weekly duel reward claimed',
    `updated_at`               TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_uad_score` (`act_id`, `user_score`),
    KEY `idx_uad_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 3057 OccupiedWar (地格争夺, missing game-server RPC 930145/930169/930174 + full single-server state machine)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_occupied_war` (
    `user_id`             BIGINT        NOT NULL,
    `act_id`              BIGINT        NOT NULL DEFAULT 3057001,
    `alliance_id`         BIGINT        NOT NULL DEFAULT 0          COMMENT 'User alliance id (0=solo simulated alliance)',
    `season_id`           INT           NOT NULL DEFAULT 1          COMMENT 'Current OccupiedWar season index',
    `round_id`            INT           NOT NULL DEFAULT 1          COMMENT 'Current round (1..4)',
    `stage_status`        TINYINT       NOT NULL DEFAULT 4          COMMENT '1=WaitingMatch,2=Matching,3=Preparing,4=Battling,5=RoundEnd',
    `war_id`              BIGINT        NOT NULL DEFAULT 305700101  COMMENT 'Simulated single-server battle instance id',
    `choose_time_idx`     VARCHAR(64)   NOT NULL DEFAULT '[0]'      COMMENT 'JSON array of chosen time slot indices',
    `choose_time_set`     TINYINT(1)    NOT NULL DEFAULT 0          COMMENT '0=not manually chosen, 1=chosen',
    `joined`              TINYINT(1)    NOT NULL DEFAULT 0          COMMENT '0=not in battlefield, 1=joined battlefield',
    `alli_node_id`        BIGINT        NOT NULL DEFAULT 9          COMMENT 'Alliance base node id (9/18/27/36/45/54)',
    `user_ladder_xp`      INT           NOT NULL DEFAULT 100        COMMENT 'Personal ladder XP / rank points',
    `alli_ladder_xp`      INT           NOT NULL DEFAULT 100        COMMENT 'Alliance ladder XP / tier points',
    `prev_user_ladder_xp` INT           NOT NULL DEFAULT 100        COMMENT 'Personal ladder XP before last settlement',
    `prev_alli_ladder_xp` INT           NOT NULL DEFAULT 100        COMMENT 'Alliance ladder XP before last settlement',
    `kill_score`          INT           NOT NULL DEFAULT 0          COMMENT 'Battle kill & occupy score',
    `inspire_score`       INT           NOT NULL DEFAULT 0          COMMENT 'Inspire contribution score',
    `item_score`          INT           NOT NULL DEFAULT 0          COMMENT 'Battle item usage score',
    `airdrop_score`       INT           NOT NULL DEFAULT 0          COMMENT 'Airdrop supply score',
    `terri_score`         BIGINT        NOT NULL DEFAULT 0          COMMENT 'Current round alliance territory points',
    `occupied_nodes_json` VARCHAR(1024) NOT NULL DEFAULT '[9]'      COMMENT 'JSON array of occupied node IDs',
    `enemy_scores_json`   VARCHAR(512)  NOT NULL DEFAULT '{}'       COMMENT 'JSON map of simulated rival alliance territory scores',
    `inspire_count`       INT           NOT NULL DEFAULT 0          COMMENT 'Inspire level (0..10)',
    `coupons`             BIGINT        NOT NULL DEFAULT 500        COMMENT 'OccupiedWar tactical coupons',
    `pay_score`           INT           NOT NULL DEFAULT 0          COMMENT 'Accumulated battle pass / pay score',
    `stage_reward_mask`   INT           NOT NULL DEFAULT 0          COMMENT 'Bitmask of claimed personal score stage rewards (6 tiers)',
    `pay_reward_mask`     INT           NOT NULL DEFAULT 0          COMMENT 'Bitmask of claimed pay score stage rewards (5 tiers)',
    `airdrop_bought_json` VARCHAR(512)  NOT NULL DEFAULT '[]'       COMMENT 'JSON array of bought airdrop indices',
    `shop_bought_json`    VARCHAR(512)  NOT NULL DEFAULT '{}'       COMMENT 'JSON map: {"itemGid":boughtCount}',
    `army_json`           VARCHAR(1024) NOT NULL DEFAULT '{}'       COMMENT 'JSON map: {"warriorGid":count} idle battlefield army',
    `wound_json`          VARCHAR(1024) NOT NULL DEFAULT '{}'       COMMENT 'JSON map: {"warriorGid":count} wounded soldiers',
    `cure_json`           VARCHAR(1024) NOT NULL DEFAULT '{}'       COMMENT 'JSON map: {"warriorGid":count} curing soldiers',
    `cure_finish_time`    BIGINT        NOT NULL DEFAULT 0          COMMENT 'Hospital cure finish timestamp (seconds, 0=idle)',
    `battle_records_json` MEDIUMTEXT                                COMMENT 'JSON array of settled round records (max 20)',
    `settled`             TINYINT(1)    NOT NULL DEFAULT 0          COMMENT '0=round active, 1=round settled',
    `updated_at`          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_uow_score` (`act_id`, `user_ladder_xp`),
    KEY `idx_uow_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 3071 CarnivalAncientWar (远古大陆狂欢, RPC 500002-500034)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_carnival_ancient_war` (
    `user_id`           BIGINT        NOT NULL,
    `act_id`            BIGINT        NOT NULL DEFAULT 3071001,
    `aw_status`         TINYINT       NOT NULL DEFAULT 1        COMMENT '0,2,4=preparing stage 1..3; 1,3,5=fighting stage 1..3; 6=all ended',
    `joined`            TINYINT(1)    NOT NULL DEFAULT 0        COMMENT '0=outside, 1=in ancient war battlefield',
    `join_num`          INT           NOT NULL DEFAULT 0        COMMENT 'Cumulative entry count (0 means firstJoin=true)',
    `kill_score`        BIGINT        NOT NULL DEFAULT 0        COMMENT 'Cumulative kill score (k_sc)',
    `personal_score`    BIGINT        NOT NULL DEFAULT 0        COMMENT 'Cumulative personal score (p_sc, leaderboard key)',
    `wound_task_score`  BIGINT        NOT NULL DEFAULT 0        COMMENT 'Battle supply / wound milestone progress (t.c)',
    `task_step`         INT           NOT NULL DEFAULT 1        COMMENT '1-based current battle supply stage (1..5)',
    `task_claimed_mask` INT           NOT NULL DEFAULT 0        COMMENT 'Bitmask of claimed battle supply tiers (bit step-1)',
    `coupons`           BIGINT        NOT NULL DEFAULT 300      COMMENT 'Ancient war battlefield coupons (c)',
    `wall_hp`           INT           NOT NULL DEFAULT 10000    COMMENT 'Current wall HP (chp)',
    `wall_max_hp`       INT           NOT NULL DEFAULT 10000    COMMENT 'Max wall HP (mhp)',
    `army_json`         VARCHAR(1024) NOT NULL DEFAULT '{}'     COMMENT 'JSON map: {"warriorGid":count} idle army',
    `wound_json`        VARCHAR(1024) NOT NULL DEFAULT '{}'     COMMENT 'JSON map: {"warriorGid":count} wounded soldiers',
    `cure_json`         VARCHAR(1024) NOT NULL DEFAULT '{}'     COMMENT 'JSON map: {"warriorGid":count} curing soldiers',
    `cure_finish_time`  BIGINT        NOT NULL DEFAULT 0        COMMENT 'Hospital cure finish timestamp (seconds, 0=idle)',
    `item_buy_json`     VARCHAR(512)  NOT NULL DEFAULT '{}'     COMMENT 'JSON map: {"itemGid":buyTimes}',
    `item_buffs_json`   VARCHAR(512)  NOT NULL DEFAULT '{}'     COMMENT 'JSON map: {"itemGid":expireSec}',
    `march_count`       INT           NOT NULL DEFAULT 0        COMMENT 'Simulated marches executed in ancient war',
    `history_json`      MEDIUMTEXT                              COMMENT 'JSON array of historical battle entries (max 20)',
    `updated_at`        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_ucaw_score` (`act_id`, `personal_score`),
    KEY `idx_ucaw_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES (
    'V019',
    'AOZ 1.3.885 Phase 5 Wave 5.1: AllianceDuel (3085), OccupiedWar (3057), CarnivalAncientWar (3071)'
);

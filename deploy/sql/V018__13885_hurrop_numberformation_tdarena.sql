-- ============================================================================
-- AOZ 1.3.885 Phase 4 Batch 5 GameplayB Migration (V018)
-- Modules (4 standalone high-value 1.3.885 gameplay activities, 48 RPC actions):
--   1. 3083 HurrOp (飓风行动, RPC 971100-971112):
--        doomsday_game1.user_hurr_op
--   2. 3084 HurrOpLottery (飓风行动抽奖, RPC 971130-971133):
--        doomsday_game1.user_hurr_op_lottery
--   3. 3107 NumberFormation (秘仪千机 4 合一, RPC 970009-970019/970021/970023/970025-970026):
--        doomsday_game1.user_number_formation
--   4. 3105 TDArena (塔防争霸, RPC 830416-830431):
--        doomsday_game1.user_td_arena
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. 3083 HurrOp (飓风行动, 971100-971112)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_hurr_op` (
    `user_id`            BIGINT        NOT NULL,
    `act_id`             BIGINT        NOT NULL DEFAULT 3083001,
    `current_day`        INT           NOT NULL DEFAULT 1    COMMENT 'Current active day (1..5)',
    `build_phase`        TINYINT       NOT NULL DEFAULT 1    COMMENT '1=build phase, 2=honours settlement phase',
    `user_score`         BIGINT        NOT NULL DEFAULT 0    COMMENT 'Cumulative personal mobilization points',
    `day_scores_json`    VARCHAR(512)  NOT NULL DEFAULT '{}' COMMENT 'JSON map: {"1":score,...,"5":score}',
    `server_reward_mask` INT           NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed server contribution phase rewards',
    `day_reward_json`    VARCHAR(1024) NOT NULL DEFAULT '{}' COMMENT 'JSON map: {"1":bitmask,...,"5":bitmask} of claimed daily score milestones',
    `bp_bought`          TINYINT(1)    NOT NULL DEFAULT 0    COMMENT '0=free BP, 1=paid BP unlocked',
    `bp_free_mask`       BIGINT        NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed free BP levels (bit level-1)',
    `bp_paid_mask`       BIGINT        NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed paid BP levels (bit level-1)',
    `bp_extra_claimed`   INT           NOT NULL DEFAULT 0    COMMENT 'Number of post-max-level extra BP chests claimed',
    `award_claimed`      TINYINT(1)    NOT NULL DEFAULT 0    COMMENT 'Phase 2 honours settlement reward claimed flag',
    `thumb_ranks_json`   VARCHAR(128)  NOT NULL DEFAULT '[]' COMMENT 'JSON array of top3 ranks (1..3) thumbed by this user',
    `thumb_received`     INT           NOT NULL DEFAULT 0    COMMENT 'Total thumbs received in honours settlement',
    `share_count`        INT           NOT NULL DEFAULT 0    COMMENT 'Total share count',
    `updated_at`         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_uho_score` (`act_id`, `user_score`),
    KEY `idx_uho_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 3084 HurrOpLottery (飓风行动抽奖, 971130-971133)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_hurr_op_lottery` (
    `user_id`            BIGINT       NOT NULL,
    `act_id`             BIGINT       NOT NULL DEFAULT 3084001,
    `total_draws`        INT          NOT NULL DEFAULT 0    COMMENT 'Cumulative lottery draws',
    `pity_count`         INT          NOT NULL DEFAULT 0    COMMENT 'Draws since last grand prize (guaranteed at 50)',
    `need_guide`         TINYINT(1)   NOT NULL DEFAULT 1    COMMENT '1=needs free tutorial fire draw, 0=completed',
    `day_date`           VARCHAR(16)  NOT NULL DEFAULT ''   COMMENT 'UTC yyyy-MM-dd for daily guarantee reset',
    `day_score`          INT          NOT NULL DEFAULT 0    COMMENT 'Daily accumulated draw points',
    `day_reward_claimed` TINYINT(1)   NOT NULL DEFAULT 0    COMMENT '0=not claimed today, 1=claimed today',
    `reward_logs_json`   MEDIUMTEXT                         COMMENT 'JSON array of recent draw logs [{gid,lvl,cnt,t}] (max 50)',
    `updated_at`         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_uhol_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 3107 NumberFormation (秘仪千机 4 合一: Bingo + DoubleBp + ExchangeShop + Lattice)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_number_formation` (
    `user_id`             BIGINT        NOT NULL,
    `act_id`              BIGINT        NOT NULL DEFAULT 3107001,
    `round_count`         INT           NOT NULL DEFAULT 1    COMMENT 'Current Bingo round index (1-based)',
    `matrix_level`        INT           NOT NULL DEFAULT 1    COMMENT '1=Apprentice, 2=Sorcerer, 3=King',
    `board_json`          VARCHAR(512)  NOT NULL DEFAULT '[]' COMMENT 'JSON array of 25 distinct board numbers in 1..50',
    `drawn_numbers_json`  VARCHAR(512)  NOT NULL DEFAULT '[]' COMMENT 'JSON array of all drawn numbers in current round (1..50)',
    `lit_numbers_json`    VARCHAR(512)  NOT NULL DEFAULT '[]' COMMENT 'JSON array of lit numbers present on current 5x5 board',
    `total_lines`         INT           NOT NULL DEFAULT 0    COMMENT 'Cumulative completed lines across all rounds (rank score)',
    `score`               INT           NOT NULL DEFAULT 0    COMMENT 'DoubleBp cumulative EXP score',
    `ultimate_status`     TINYINT       NOT NULL DEFAULT 0    COMMENT '0=locked, 1=unlocked/claimable, 2=claimed',
    `stage_reward_mask`   INT           NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed Bingo cumulative line stage rewards',
    `tutorial_claimed`    TINYINT(1)    NOT NULL DEFAULT 0    COMMENT '0=tutorial starter reward unclaimed, 1=claimed',
    `upgrade_card_active` TINYINT(1)    NOT NULL DEFAULT 0    COMMENT '0=inactive, 1=upgrade card activated for next round',
    `bp_bought`           TINYINT(1)    NOT NULL DEFAULT 0    COMMENT '0=free DoubleBp, 1=paid DoubleBp unlocked',
    `bp_free_mask`        BIGINT        NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed free DoubleBp tiers',
    `bp_paid_mask`        BIGINT        NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed paid DoubleBp tiers',
    `bp_task_json`        VARCHAR(1024) NOT NULL DEFAULT '{}' COMMENT 'JSON map: {"taskId": claimCount} (0/1/2)',
    `bp_extra_claimed`    INT           NOT NULL DEFAULT 0    COMMENT 'Count of post-max DoubleBp gacha chests claimed',
    `shop_limits_json`    VARCHAR(1024) NOT NULL DEFAULT '{}' COMMENT 'JSON map: {"configId": boughtCount}',
    `lattice_task_mask`   INT           NOT NULL DEFAULT 0    COMMENT '16-bit mask of claimed 4x4 Sudoku lattice grid tasks (1..16)',
    `lattice_box_mask`    INT           NOT NULL DEFAULT 0    COMMENT '9-bit mask of claimed Sudoku line/final boxes (1..9)',
    `records_json`        MEDIUMTEXT                          COMMENT 'JSON array of personal round reward records (max 30)',
    `updated_at`          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_unf_lines` (`act_id`, `total_lines`),
    KEY `idx_unf_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 3105 TDArena (塔防争霸, 830416-830431)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_td_arena` (
    `user_id`            BIGINT        NOT NULL,
    `act_id`             BIGINT        NOT NULL DEFAULT 3105001,
    `best_score`         INT           NOT NULL DEFAULT 0    COMMENT 'Historical best single-run score (r)',
    `week_max_score`     INT           NOT NULL DEFAULT 0    COMMENT 'Current week best score (w_s, leaderboard score)',
    `last_week_rank`     INT           NOT NULL DEFAULT 0    COMMENT 'Last week rank (l_w_r)',
    `last_week_score`    INT           NOT NULL DEFAULT 0    COMMENT 'Last week score (l_w_s)',
    `current_wave`       INT           NOT NULL DEFAULT 0    COMMENT '0=idle, >=1=active run wave (w)',
    `current_score`      INT           NOT NULL DEFAULT 0    COMMENT 'Score accumulated in active run (s)',
    `current_hp`         INT           NOT NULL DEFAULT 20   COMMENT 'Base HP in active run (h)',
    `current_money`      INT           NOT NULL DEFAULT 300  COMMENT 'Battle money in active run (m)',
    `current_key`        VARCHAR(64)   NOT NULL DEFAULT ''   COMMENT 'Active wave validation key',
    `revived_in_run`     TINYINT(1)    NOT NULL DEFAULT 0    COMMENT '0=can revive once, 1=already revived in this run (rv)',
    `revive_coins`       INT           NOT NULL DEFAULT 1    COMMENT 'Available revive coins (r_c)',
    `left_challenges`    INT           NOT NULL DEFAULT 3    COMMENT 'Remaining challenge attempts today (left)',
    `buy_cursor`         INT           NOT NULL DEFAULT 0    COMMENT 'Daily challenge purchase cost tier cursor (0-based)',
    `challenge_date`     VARCHAR(16)   NOT NULL DEFAULT ''   COMMENT 'UTC yyyy-MM-dd for daily challenge/task reset',
    `total_runs`         INT           NOT NULL DEFAULT 0    COMMENT 'Total completed runs',
    `sb_claimed_date`    VARCHAR(16)   NOT NULL DEFAULT ''   COMMENT 'UTC yyyy-MM-dd when surprise boss reward was claimed',
    `sb_wave`            INT           NOT NULL DEFAULT 3    COMMENT 'Surprise boss spawn wave for active run',
    `sb_killed`          TINYINT(1)    NOT NULL DEFAULT 0    COMMENT '1=surprise boss killed in active run',
    `run_state_json`     MEDIUMTEXT                          COMMENT 'JSON active run state (towers, items, loot choices, telemetry counts)',
    `bp_bought`          TINYINT(1)    NOT NULL DEFAULT 0    COMMENT '0=free TD Arena BP, 1=paid BP unlocked (ul)',
    `bp_score`           INT           NOT NULL DEFAULT 0    COMMENT 'TD Arena BP EXP score (s)',
    `bp_free_mask`       BIGINT        NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed free BP stages',
    `bp_paid_mask`       BIGINT        NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed paid BP stages',
    `bp_extra_claimed`   INT           NOT NULL DEFAULT 0    COMMENT 'Post-max gacha chests claimed',
    `task_progress_json` VARCHAR(1024) NOT NULL DEFAULT '{}' COMMENT 'JSON map: {"taskId":{"prog":n,"cc":m}}',
    `ordnance_shop_json` MEDIUMTEXT                          COMMENT 'JSON ordnance shop state (refreshCount, nextRefresh, shopItems, userItems)',
    `tower_skins_json`   VARCHAR(512)  NOT NULL DEFAULT '[]' COMMENT 'JSON array of owned TD tower skins [{gid,e}]',
    `updated_at`         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_utda_week_score` (`act_id`, `week_max_score`),
    KEY `idx_utda_best_score` (`act_id`, `best_score`),
    KEY `idx_utda_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES (
    'V018',
    'AOZ 1.3.885 Phase 4 Batch 5 GameplayB: HurrOp (3083), HurrOpLottery (3084), NumberFormation (3107), TDArena (3105)'
);

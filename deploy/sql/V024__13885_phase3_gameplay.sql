-- ============================================================================
-- AOZ 1.3.885 Phase 3 Migration (V024):
--   ExpeditionTrials (971401-971414)
--   Activity_Unity / MultipleConsume (89610, 89620-89625, 89630, 89640, 730214)
--   4th/8th Anniversary Annals Reward (61560)
--   Laba Times Reward (80032, 80033)
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. ExpeditionTrials per-user per-region progress & troop formation
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_etrials_region` (
    `user_id`              BIGINT        NOT NULL,
    `region_type`          INT           NOT NULL COMMENT '1=Adjutant,2=Titan,3=WarPlane,4=Biochemistry,5=Equipment,6=Overall',
    `curr_level`           INT           NOT NULL DEFAULT 0  COMMENT 'Next unpassed level GID, or -1 if all finished',
    `max_first_pass_level` INT           NOT NULL DEFAULT 0  COMMENT 'Max first-passed level GID',
    `passed_count`         INT           NOT NULL DEFAULT 0  COMMENT 'Total passed levels in this region',
    `failed_count`         INT           NOT NULL DEFAULT 0  COMMENT 'Daily failed attempts count',
    `failed_date`          VARCHAR(16)   NOT NULL DEFAULT '' COMMENT 'UTC YYYY-MM-DD for daily failed count reset',
    `auto_fight`           TINYINT(1)    NOT NULL DEFAULT 0  COMMENT 'Auto-fight toggle',
    `troops_set`           TINYINT(1)    NOT NULL DEFAULT 0  COMMENT 'Whether user configured troops for this region',
    `soldiers_json`        VARCHAR(2048) NOT NULL DEFAULT '[]' COMMENT 'JSON flat int array [gid, count, ...]',
    `fighter_id`           INT           NOT NULL DEFAULT 0  COMMENT 'Selected warplane fighter ID',
    `quick_fight_level`    INT           NOT NULL DEFAULT 0  COMMENT 'Veteran quick-jump level GID (0 if none)',
    `updated_at`           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `region_type`),
    KEY `idx_uetr_rank` (`region_type`, `passed_count`, `updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. ExpeditionTrials milestone claimed targets
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_etrials_milestone` (
    `user_id`    BIGINT    NOT NULL,
    `target`     INT       NOT NULL COMMENT 'Target total passed levels across all regions',
    `claimed_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `target`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. ExpeditionTrials weekly shop purchase records
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_etrials_shop` (
    `user_id`      BIGINT      NOT NULL,
    `week_key`     VARCHAR(16) NOT NULL COMMENT 'ISO week key e.g. 2026-W51',
    `shop_id`      INT         NOT NULL COMMENT 'Shop config item id',
    `bought_count` INT         NOT NULL DEFAULT 0,
    `updated_at`   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `week_key`, `shop_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. ExpeditionTrials battle reports & replay seeds
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_etrials_battle_report` (
    `id`                BIGINT        NOT NULL AUTO_INCREMENT,
    `user_id`           BIGINT        NOT NULL,
    `region_type`       INT           NOT NULL,
    `level_gid`         INT           NOT NULL,
    `win`               TINYINT(1)    NOT NULL DEFAULT 1,
    `playback_id`       BIGINT        NOT NULL,
    `battle_time_sec`   BIGINT        NOT NULL,
    `atk_soldiers_json` VARCHAR(2048) NOT NULL DEFAULT '[]',
    `def_soldiers_json` VARCHAR(2048) NOT NULL DEFAULT '[]',
    `rewards_json`      VARCHAR(2048) NOT NULL DEFAULT '[]',
    `created_at`        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_uetbr_user_region` (`user_id`, `region_type`, `battle_time_sec`),
    KEY `idx_uetbr_pbid` (`playback_id`)
) ENGINE=InnoDB AUTO_INCREMENT=971400001 DEFAULT CHARSET=utf8mb4;

-- 5. Activity_Unity / MultipleConsume BP + Cultivate + ExtraDrop + Accumulate Top-Up
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_multiple_consume_state` (
    `user_id`           BIGINT        NOT NULL,
    `total_exp`         INT           NOT NULL DEFAULT 0  COMMENT 'Cumulative cultivate/BP exp',
    `rank_score`        BIGINT        NOT NULL DEFAULT 0  COMMENT 'Cross/server cultivate rank score',
    `bp_unlock_mask`    INT           NOT NULL DEFAULT 0  COMMENT 'bit0=BP1, bit1=BP2',
    `free_claimed_mask` INT           NOT NULL DEFAULT 0  COMMENT 'Bitmask of claimed free BP levels (bit (lv-1))',
    `bp1_claimed_mask`  INT           NOT NULL DEFAULT 0  COMMENT 'Bitmask of claimed BP1 levels',
    `bp2_claimed_mask`  INT           NOT NULL DEFAULT 0  COMMENT 'Bitmask of claimed BP2 levels',
    `acc_total_mojo`    INT           NOT NULL DEFAULT 0  COMMENT 'Accumulated top-up mojo for 89640',
    `acc_claimed_mask`  INT           NOT NULL DEFAULT 0  COMMENT 'Bitmask of claimed accumulate tiers (bit (o-1))',
    `drop_counts_json`  VARCHAR(512)  NOT NULL DEFAULT '{}' COMMENT 'JSON map of dropPath(1001..1004) -> count',
    `cross_activity_id` BIGINT        NOT NULL DEFAULT 0,
    `cross_group_id`    INT           NOT NULL DEFAULT 0,
    `updated_at`        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_umcs_rank` (`rank_score`, `updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Phase 3 Misc State: 4th/8th Anniversary Annals Reward (61560) & PopPanelSuit Reward (730214)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase3_misc_state` (
    `user_id`               BIGINT       NOT NULL,
    `annals_reward_claimed` TINYINT(1)   NOT NULL DEFAULT 0  COMMENT '61560 ForthAnniversaryAnnalsTakeReward claimed',
    `suit_reward_got`       TINYINT(1)   NOT NULL DEFAULT 0  COMMENT '730214 TakePopPanelSuitReward claimed',
    `suit_parts_json`       VARCHAR(512) NOT NULL DEFAULT '[]' COMMENT 'Collected suit part GIDs fallback',
    `updated_at`            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. Laba Times Reward State (80032 / 80033)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_laba_times_reward` (
    `user_id`             BIGINT       NOT NULL,
    `activity_id`         BIGINT       NOT NULL DEFAULT 0,
    `play_count`          INT          NOT NULL DEFAULT 0  COMMENT 'Total Laba spins for this activity',
    `claimed_stages_json` VARCHAR(512) NOT NULL DEFAULT '[]' COMMENT 'JSON int array of claimed s_id thresholds',
    `updated_at`          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES ('V024', '13885 Phase 3: ExpeditionTrials (971401-971414), Activity_Unity/MultipleConsume (89610-89640, 730214), AnnalsReward (61560), LabaTimesReward (80032-80033)')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);

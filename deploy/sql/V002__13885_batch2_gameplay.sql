-- AOZ 1.3.885 Gameplay Landing Migration V002 (Batch 2)
-- Modules:
--   1. activity_sevendays (SevenDayPlan, RPC 971700-971703)
--   2. activity_armsrace  (ArmsRace,     RPC 971020-971023)
--   3. risingsunstore     (RisingSun,    RPC 930340-930342)
--   4. cosmetic           (Cosmetic,     RPC 60044-60047)
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `schema_migrations` (
    `version` VARCHAR(32) NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_seven_day_plan` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9717001,
    `current_day` INT NOT NULL DEFAULT 3,
    `score` INT NOT NULL DEFAULT 0,
    `task_progress_json` TEXT,
    `task_claimed_mask` BIGINT NOT NULL DEFAULT 0,
    `stage_base_mask` INT NOT NULL DEFAULT 0,
    `stage_vip_mask` INT NOT NULL DEFAULT 0,
    `challenge_killed_mask` INT NOT NULL DEFAULT 0,
    `challenge_claimed_mask` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_seven_day_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_arms_race` (
    `user_id` BIGINT NOT NULL,
    `season_id` BIGINT NOT NULL DEFAULT 9710201,
    `stage_day` INT NOT NULL DEFAULT 1,
    `stage_type` INT NOT NULL DEFAULT 1,
    `stage_score` INT NOT NULL DEFAULT 0,
    `badge_count` INT NOT NULL DEFAULT 0,
    `score_box_mask` INT NOT NULL DEFAULT 0,
    `badge_box_mask` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `season_id`),
    KEY `idx_arms_race_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_rising_sun_store` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9303401,
    `cur_group` INT NOT NULL DEFAULT 1,
    `bought_mask_g1` INT NOT NULL DEFAULT 0,
    `bought_mask_g2` INT NOT NULL DEFAULT 0,
    `bought_mask_g3` INT NOT NULL DEFAULT 0,
    `need_change` TINYINT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_rising_sun_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_cosmetic` (
    `user_id` BIGINT NOT NULL,
    `cosmetic_point` INT NOT NULL DEFAULT 120,
    `visible` TINYINT NOT NULL DEFAULT 1,
    `wear_bg_gid` INT NOT NULL DEFAULT 0,
    `unlocked_bg_mask` INT NOT NULL DEFAULT 3,
    `claimed_stage_mask` INT NOT NULL DEFAULT 0,
    `source_points_json` VARCHAR(512) NOT NULL DEFAULT '',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_cosmetic_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `schema_migrations` (`version`, `description`) VALUES
    ('V001', 'AOZ 1.3.885 Batch 1 gameplay: MonthPay and TitanPlan'),
    ('V002', 'AOZ 1.3.885 Batch 2 gameplay: SevenDayPlan, ArmsRace, RisingSunStore, Cosmetic');

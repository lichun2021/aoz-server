-- AOZ 1.3.885 Gameplay Landing Migration V005 (Stage 3 / Batch 3 P2)
-- Modules:
--  11. actsheep             (ThreeTiles / Sheep Game,     RPC 970100-970103, 970105-970108, 971009-971010)
--  12. actpinballmachine    (Pinball & CommExchange,      RPC 970610-970619)
--  13. digores / dt         (DigMaster & TreasureDigging, RPC 970001-970007, 930200-930204, 930210)
--  14. tlous                (TLOUS / Challenge / GLevel,  RPC 940070-940073, 940080-940084, 940090-940093)
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `schema_migrations` (
    `version` VARCHAR(32) NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_sheep_game` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9701001,
    `power` INT NOT NULL DEFAULT 10,
    `max_power` INT NOT NULL DEFAULT 20,
    `current_level` INT NOT NULL DEFAULT 0,
    `passed_mask` INT NOT NULL DEFAULT 0,
    `stage_claimed_mask` INT NOT NULL DEFAULT 0,
    `quest_claimed_mask` INT NOT NULL DEFAULT 0,
    `daily_attempts` INT NOT NULL DEFAULT 0,
    `board_json` TEXT,
    `slot_json` TEXT,
    `guide_done` TINYINT NOT NULL DEFAULT 0,
    `last_reset_date` VARCHAR(16) NOT NULL DEFAULT '',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_sheep_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_pinball` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9706101,
    `tickets` INT NOT NULL DEFAULT 10,
    `score` INT NOT NULL DEFAULT 0,
    `draw_count` INT NOT NULL DEFAULT 0,
    `bp_unlocked` TINYINT NOT NULL DEFAULT 0,
    `bp_claimed_mask` INT NOT NULL DEFAULT 0,
    `score_claimed_mask` INT NOT NULL DEFAULT 0,
    `shop_bought_json` TEXT,
    `tutorial_done` TINYINT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_pinball_score` (`act_id`, `score`),
    KEY `idx_pinball_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_dig_ores` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9700001,
    `pickaxes` INT NOT NULL DEFAULT 15,
    `depth` INT NOT NULL DEFAULT 0,
    `score` INT NOT NULL DEFAULT 0,
    `grid_json` TEXT,
    `bp_unlocked` TINYINT NOT NULL DEFAULT 0,
    `bp_claimed_mask` INT NOT NULL DEFAULT 0,
    `score_claimed_mask` INT NOT NULL DEFAULT 0,
    `depth_claimed_mask` INT NOT NULL DEFAULT 0,
    `dt_level` INT NOT NULL DEFAULT 1,
    `dt_grid_mask` INT NOT NULL DEFAULT 0,
    `dt_stage_claimed_mask` INT NOT NULL DEFAULT 0,
    `dt_task_claimed_mask` INT NOT NULL DEFAULT 0,
    `guide_done` TINYINT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_dig_ores_score` (`act_id`, `score`),
    KEY `idx_dig_ores_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_tlous` (
    `user_id` BIGINT NOT NULL,
    `main_max_stage` INT NOT NULL DEFAULT 0,
    `main_passed_mask` INT NOT NULL DEFAULT 0,
    `main_rewarded_mask` INT NOT NULL DEFAULT 0,
    `chall_passed_mask` INT NOT NULL DEFAULT 0,
    `chall_rewarded_mask` INT NOT NULL DEFAULT 0,
    `chall_group_mask` INT NOT NULL DEFAULT 0,
    `glevel_passed_mask` INT NOT NULL DEFAULT 0,
    `glevel_rewarded_mask` INT NOT NULL DEFAULT 0,
    `active_mode` INT NOT NULL DEFAULT -1,
    `active_stage` INT NOT NULL DEFAULT 0,
    `daily_attempts` INT NOT NULL DEFAULT 0,
    `last_reset_date` VARCHAR(16) NOT NULL DEFAULT '',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_tlous_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `schema_migrations` (`version`, `description`) VALUES
    ('V005', 'AOZ 1.3.885 Stage 3 / Batch 3 P2 gameplay: ActSheep, ActPinballMachine, DigOres/DT, TLOUS');

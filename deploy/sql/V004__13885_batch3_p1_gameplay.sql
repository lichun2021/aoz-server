-- AOZ 1.3.885 Gameplay Landing Migration V004 (Stage 2 / Batch 3 P1)
-- Modules:
--   6. collection             (Collection System,        RPC 971201-971209)
--   7. warplane               (Warplane Wingman,         RPC 62012-62013)
--   8. activity_herobonds     (Hero Bonds,               RPC 970700-970701)
--   9. adjutantlottery        (Adjutant Lottery Rank,    RPC 930133)
--  10. activity_magicworkshop (Magic Workshop,           RPC 971350-971358)
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `schema_migrations` (
    `version` VARCHAR(32) NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_collection` (
    `user_id` BIGINT NOT NULL,
    `owned_json` MEDIUMTEXT,
    `stars_json` TEXT,
    `wish_gid` INT NOT NULL DEFAULT 0,
    `wish_progress` INT NOT NULL DEFAULT 0,
    `wish_claimed_mask` INT NOT NULL DEFAULT 0,
    `recruit_count` INT NOT NULL DEFAULT 0,
    `last_free_ts` BIGINT NOT NULL DEFAULT 0,
    `active_skins_json` TEXT,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_collection_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_warplane_wingman` (
    `user_id` BIGINT NOT NULL,
    `equip_levels_json` TEXT,
    `skill_levels_json` TEXT,
    `wingman_slots_json` TEXT,
    `wingman_power` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_warplane_wingman_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_hero_bonds` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9707001,
    `bonds_json` TEXT,
    `total_stars` INT NOT NULL DEFAULT 0,
    `claimed_mask` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_hero_bonds_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_adjutant_lottery` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9301301,
    `coin_count` INT NOT NULL DEFAULT 0,
    `free_coin_count` INT NOT NULL DEFAULT 1,
    `draw_count` INT NOT NULL DEFAULT 0,
    `stage_mask` INT NOT NULL DEFAULT 0,
    `shards_json` TEXT,
    `mastery_level` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_adjutant_lottery_score` (`act_id`, `draw_count`),
    KEY `idx_adjutant_lottery_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_magic_workshop` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9713501,
    `stamina` INT NOT NULL DEFAULT 100,
    `stamina_mult` INT NOT NULL DEFAULT 1,
    `score` INT NOT NULL DEFAULT 0,
    `bp_level` INT NOT NULL DEFAULT 1,
    `bp_claimed_mask` INT NOT NULL DEFAULT 0,
    `score_claimed_mask` INT NOT NULL DEFAULT 0,
    `handbook_json` MEDIUMTEXT,
    `board_json` TEXT,
    `orders_json` TEXT,
    `mastery_lv` INT NOT NULL DEFAULT 0,
    `guide_done` TINYINT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_magic_workshop_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `schema_migrations` (`version`, `description`) VALUES
    ('V004', 'AOZ 1.3.885 Stage 2 / Batch 3 P1 gameplay: Collection, WarplaneWingman, HeroBonds, AdjutantLottery, MagicWorkshop');

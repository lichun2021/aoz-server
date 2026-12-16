-- AOZ 1.3.885 Gameplay Migration V014 (Phase 2 Worker 3)
-- Modules:
--   1. ForeverGuardian / CityGuard (60030-60034): LevelUpCityGuard, ShadeCityGuard, WearCityGuard, RecordCityGuardGuide, ShareCityGuard
--   2. ForeverCastle / ForeverSkins (60040-60042): CityBuffLevelUp, ShareCitySkin, CitySkinSwitch
--   3. ForeverCitySkill (971235-971237): ForeverCitySkillClaim, ForeverCitySkillQueryInfo, ForeverCitySkillUse
--   4. ZombiePet Potential Awakening (870020): ZombiePetPotentialLevelUp (type=1 potential part, type=2 battle skill)
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `schema_migrations` (
    `version` VARCHAR(32) NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_forever_guardian` (
    `user_id` BIGINT NOT NULL,
    `guardian_gid` INT NOT NULL,
    `level` INT NOT NULL DEFAULT 1,
    `stage` INT NOT NULL DEFAULT 1,
    `color_type` INT NOT NULL DEFAULT 0,
    `rare` INT NOT NULL DEFAULT 0,
    `unlocked_colors_json` VARCHAR(512) NOT NULL DEFAULT '[0]',
    `wearing` TINYINT(1) NOT NULL DEFAULT 0,
    `power` INT NOT NULL DEFAULT 0,
    `updated_at` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`, `guardian_gid`),
    KEY `idx_ufg_user` (`user_id`),
    KEY `idx_ufg_wearing` (`user_id`, `wearing`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_forever_guardian_meta` (
    `user_id` BIGINT NOT NULL,
    `guide_done` TINYINT(1) NOT NULL DEFAULT 0,
    `skin_switch` TINYINT(1) NOT NULL DEFAULT 1,
    `daily_claim_date` VARCHAR(16) NOT NULL DEFAULT '',
    `daily_claim_count` INT NOT NULL DEFAULT 0,
    `updated_at` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_forever_city_skill` (
    `user_id` BIGINT NOT NULL,
    `skill_gid` INT NOT NULL,
    `skin_gid` INT NOT NULL DEFAULT 69074950,
    `activation_id` BIGINT NOT NULL DEFAULT 0,
    `start_time` BIGINT NOT NULL DEFAULT 0,
    `effect_end_time` BIGINT NOT NULL DEFAULT 0,
    `cd_end_time` BIGINT NOT NULL DEFAULT 0,
    `claim_count` INT NOT NULL DEFAULT 0,
    `claimers_json` TEXT,
    `updated_at` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`, `skill_gid`),
    KEY `idx_ufcs_effect_end` (`effect_end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_zombie_pet_potential` (
    `user_id` BIGINT NOT NULL,
    `pet_gid` INT NOT NULL,
    `entry_type` TINYINT NOT NULL COMMENT '1=potential_part(zom_p_parts), 2=battle_skill(zom_b_skills)',
    `entry_gid` INT NOT NULL,
    `level` INT NOT NULL DEFAULT 0,
    `power` INT NOT NULL DEFAULT 0,
    `updated_at` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`, `pet_gid`, `entry_type`, `entry_gid`),
    KEY `idx_uzpp_user` (`user_id`),
    KEY `idx_uzpp_user_pet` (`user_id`, `pet_gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `schema_migrations` (`version`, `description`)
VALUES ('V014', 'AOZ 1.3.885 ForeverGuardian/ForeverCastle (60030-34, 60040-42, 971235-37) & ZombiePet Potential Awakening (870020)');

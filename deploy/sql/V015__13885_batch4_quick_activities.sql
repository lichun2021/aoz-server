-- AOZ 1.3.885 Gameplay Migration V015 (Phase 3 Batch 4 Quick Activities)
-- Modules (5 client-present 1.3.885 activities):
--   1. 3111 CollectionLimitRecruit (RPC 971208-971209): user_collection_limit_recruit
--   2. 3074 OneWeekSignIn          (RPC 830030-830031): user_one_week_signin
--   3. 3090 BlindBoxParty          (RPC 971230-971234): user_blindbox_party
--   4. 3091 BlindBoxMusicGame      (RPC 971300-971305): user_blindbox_rhythm
--   5. 3092 SelectRedPackage       (RPC 971320-971322): user_select_red_package
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `schema_migrations` (
    `version` VARCHAR(32) NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. 3111 CollectionLimitRecruit (971208 LimitRecruitCollection, 971209 LimitRecruitInfo)
-- Independent cross-period pity counters:
--   guarantee_count / 50 (orange whole-card), tier1_count / 9, tier2_count / 39
CREATE TABLE IF NOT EXISTS `user_collection_limit_recruit` (
    `user_id` BIGINT NOT NULL,
    `period_id` INT NOT NULL DEFAULT 1,
    `guarantee_count` INT NOT NULL DEFAULT 0,
    `tier1_count` INT NOT NULL DEFAULT 0,
    `tier2_count` INT NOT NULL DEFAULT 0,
    `total_pulls` INT NOT NULL DEFAULT 0,
    `featured_gid` INT NOT NULL DEFAULT 71006,
    `reward_claims_json` MEDIUMTEXT,
    `end_time` BIGINT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_uclr_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 3074 OneWeekSignIn (830030 QueryNewServerSign, 830031 ClaimNewServerSign)
-- Dedicated per-user state table supporting DD_MB_SignIn_NewPlayer.prefab (7-day free + BP paid + resign)
CREATE TABLE IF NOT EXISTS `user_one_week_signin` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 3074001,
    `current_day` INT NOT NULL DEFAULT 1,
    `bp_unlocked` TINYINT(1) NOT NULL DEFAULT 0,
    `free_mask` INT NOT NULL DEFAULT 0,
    `paid_mask` INT NOT NULL DEFAULT 0,
    `resign_mask` INT NOT NULL DEFAULT 0,
    `last_sign_date` VARCHAR(16) NOT NULL DEFAULT '',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_uows_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 3090 BlindBoxParty (971230-971234 MusicFestivalParty*)
CREATE TABLE IF NOT EXISTS `user_blindbox_party` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 3090001,
    `alliance_id` BIGINT NOT NULL DEFAULT 0,
    `active_party_id` BIGINT NOT NULL DEFAULT 0,
    `party_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0=idle/ended, 1=active',
    `party_start_time` BIGINT NOT NULL DEFAULT 0,
    `party_end_time` BIGINT NOT NULL DEFAULT 0,
    `open_count` INT NOT NULL DEFAULT 0,
    `participate_count` INT NOT NULL DEFAULT 0,
    `participate_limit` INT NOT NULL DEFAULT 20,
    `claimers_json` TEXT,
    `daily_claim_date` VARCHAR(16) NOT NULL DEFAULT '',
    `daily_claim_count` INT NOT NULL DEFAULT 0,
    `total_claims` INT NOT NULL DEFAULT 0,
    `share_count` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_ubp_alliance_end` (`act_id`, `alliance_id`, `party_end_time`),
    KEY `idx_ubp_party_id` (`active_party_id`),
    KEY `idx_ubp_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 3091 BlindBoxMusicGame (971300-971305 Rhythm*)
CREATE TABLE IF NOT EXISTS `user_blindbox_rhythm` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 3091001,
    `best_score` INT NOT NULL DEFAULT 0,
    `total_score` BIGINT NOT NULL DEFAULT 0,
    `play_count` INT NOT NULL DEFAULT 0,
    `auto_play_count` INT NOT NULL DEFAULT 0,
    `active_music_index` INT NOT NULL DEFAULT 0,
    `game_start_time` BIGINT NOT NULL DEFAULT 0,
    `task_claimed_mask` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_ubr_best_score` (`act_id`, `best_score`),
    KEY `idx_ubr_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 3092 SelectRedPackage (971320-971322 RedEnvelope*)
CREATE TABLE IF NOT EXISTS `user_select_red_package` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 3092001,
    `selected_envelope_id` INT NOT NULL DEFAULT 101,
    `score` INT NOT NULL DEFAULT 0,
    `buy_counts_json` TEXT,
    `milestone_claimed_mask` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_usrp_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `schema_migrations` (`version`, `description`)
VALUES ('V015', 'AOZ 1.3.885 Phase 3 Batch 4 Quick Activities: CollectionLimitRecruit (3111), OneWeekSignIn (3074), BlindBoxParty (3090), BlindBoxMusicGame (3091), SelectRedPackage (3092)');

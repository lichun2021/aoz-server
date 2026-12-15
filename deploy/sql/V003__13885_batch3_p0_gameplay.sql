-- AOZ 1.3.885 Gameplay Landing Migration V003 (Stage 1 / Batch 3 P0)
-- Modules:
--   1. signinbp                  (NewServerSign / SignInBP, RPC 830030-830031)
--   2. activity_blindbox         (Lucky BlindBox,           RPC 971221-971227)
--   3. recallusers               (ReturnUser / Recall,     RPC 971001-971003)
--   4. giveflower                (GiveFlower,              RPC 63100-63112, 63101 new)
--   5. activity_alliancerecharge (AllianceCumRecharge,     RPC 971600-971603)
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `schema_migrations` (
    `version` VARCHAR(32) NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_signin_bp` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 8300301,
    `current_day` INT NOT NULL DEFAULT 3,
    `sign_day` INT NOT NULL DEFAULT 1,
    `bp_unlocked` TINYINT NOT NULL DEFAULT 0,
    `free_mask` INT NOT NULL DEFAULT 0,
    `paid_mask` INT NOT NULL DEFAULT 0,
    `resign_mask` INT NOT NULL DEFAULT 0,
    `last_sign_date` VARCHAR(16) NOT NULL DEFAULT '',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_signin_bp_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_blindbox` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9712201,
    `lucky_color` INT NOT NULL DEFAULT 1,
    `grid_json` TEXT,
    `score` INT NOT NULL DEFAULT 0,
    `boxes_json` TEXT,
    `milestone_mask` INT NOT NULL DEFAULT 0,
    `total_fills` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_blindbox_score` (`act_id`, `score`),
    KEY `idx_blindbox_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_recall_activity` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9710001,
    `accepted` TINYINT NOT NULL DEFAULT 0,
    `current_index` INT NOT NULL DEFAULT 0,
    `claimed_mask` INT NOT NULL DEFAULT 0,
    `last_sign_date` VARCHAR(16) NOT NULL DEFAULT '',
    `new_server_id` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_recall_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_give_flower` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 6310001,
    `send_score` INT NOT NULL DEFAULT 0,
    `charm_score` INT NOT NULL DEFAULT 0,
    `milestone_mask` INT NOT NULL DEFAULT 0,
    `charm_mask` INT NOT NULL DEFAULT 0,
    `guide_done` TINYINT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_gf_send_score` (`act_id`, `send_score`),
    KEY `idx_gf_charm_score` (`act_id`, `charm_score`),
    KEY `idx_gf_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_give_flower_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `act_id` BIGINT NOT NULL DEFAULT 6310001,
    `sender_uid` BIGINT NOT NULL,
    `receiver_uid` BIGINT NOT NULL,
    `effect_id` INT NOT NULL,
    `count` INT NOT NULL,
    `score` INT NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_gf_log_recv` (`receiver_uid`, `act_id`, `created_at`),
    KEY `idx_gf_log_send` (`sender_uid`, `act_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_alliance_cumulative_recharge` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9716001,
    `alliance_id` BIGINT NOT NULL DEFAULT 0,
    `personal_score` INT NOT NULL DEFAULT 0,
    `alliance_claimed_mask` INT NOT NULL DEFAULT 0,
    `personal_claimed_mask` INT NOT NULL DEFAULT 0,
    `thumbed_uids_json` MEDIUMTEXT,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_uacr_alliance` (`act_id`, `alliance_id`, `personal_score`),
    KEY `idx_uacr_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `alliance_cumulative_recharge` (
    `alliance_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 9716001,
    `alliance_score` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`alliance_id`, `act_id`),
    KEY `idx_acr_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `schema_migrations` (`version`, `description`) VALUES
    ('V003', 'AOZ 1.3.885 Stage 1 / Batch 3 P0 gameplay: SignInBP, BlindBox, RecallUsers, GiveFlower, AllianceCumRecharge');

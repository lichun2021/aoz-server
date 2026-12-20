-- AOZ 1.3.885 Gameplay Landing Migration V001
-- Modules:
--   1. MonthPay (SignInRecharge, RPC 930241-930243)
--   2. TitanPlan (Titan Growth Plan, RPC 730210-730213)
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `user_month_pay` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 3097001,
    `sign_days` INT NOT NULL DEFAULT 0,
    `last_sign_date` VARCHAR(16) NOT NULL DEFAULT '',
    `free_chest_date` VARCHAR(16) NOT NULL DEFAULT '',
    `total_claims` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_month_pay_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_titan_plan` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 7302001,
    `select_gid` INT NOT NULL DEFAULT 1001,
    `lock_gid` INT NOT NULL DEFAULT 0,
    `bought` TINYINT NOT NULL DEFAULT 1,
    `claimed_days_mask` INT NOT NULL DEFAULT 0,
    `free_claimed` TINYINT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_titan_plan_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO schema_migrations(version,description) VALUES ('V001','MonthPay and TitanPlan');

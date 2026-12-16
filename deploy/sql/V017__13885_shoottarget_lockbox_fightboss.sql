-- AOZ 1.3.885 Gameplay Migration V017 (Phase 4 Batch 5 GameplayA)
-- Modules (3 standalone 1.3.885 gameplay activities):
--   1. 3098 ShootTarget        (RPC 930300-930305, 930307-930309): user_shoot_target
--   2. 3079 LockBox            (RPC 970620-970625):                user_lockbox
--   3. 3069 FightBossActivity  (RPC 930220-930226, 90228-90229):   user_fight_boss
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `schema_migrations` (
    `version` VARCHAR(32) NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. 3098 ShootTarget (打靶抽奖, DrawLucky 930300-930305, 930307-930309)
-- Stores current round (draw_loop, treasure round every 5th loop), selected grand prize confId,
-- preset flag, grand prize win counts JSON, revealed cells JSON, pre-generated preview draw sequence JSON,
-- deposited pending/claimed rewards JSON, loop milestone mask, score, and draw count.
CREATE TABLE IF NOT EXISTS `user_shoot_target` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 3098001,
    `draw_loop` INT NOT NULL DEFAULT 1,
    `big_reward_conf_id` INT NOT NULL DEFAULT 0,
    `big_reward_preset` TINYINT(1) NOT NULL DEFAULT 0,
    `big_reward_counts_json` TEXT,
    `grid_cells_json` MEDIUMTEXT,
    `preview_seq_json` MEDIUMTEXT,
    `pending_rewards_json` MEDIUMTEXT,
    `claimed_rewards_json` MEDIUMTEXT,
    `loop_reward_mask` BIGINT NOT NULL DEFAULT 0,
    `score` BIGINT NOT NULL DEFAULT 0,
    `draw_count` INT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_ust_rank` (`act_id`, `score`),
    KEY `idx_ust_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 3079 LockBox (超级密码箱, 970620-970625)
-- Stores 7-day stage progression, LockBox status (0=locked, 1=unlocked, 2=opened),
-- tactical key count (5 keys unlock box), total & daily scores JSON, clues/tasks JSON,
-- claimed score-milestone bitmask (7 days * 5 tiers = 35 bits), and tutorial completion flag.
CREATE TABLE IF NOT EXISTS `user_lockbox` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 3079001,
    `current_day` INT NOT NULL DEFAULT 1,
    `box_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0=locked, 1=unlocked, 2=opened',
    `key_count` INT NOT NULL DEFAULT 0,
    `total_score` BIGINT NOT NULL DEFAULT 0,
    `day_scores_json` TEXT,
    `day_clues_json` TEXT,
    `claimed_rewards_mask` BIGINT NOT NULL DEFAULT 0,
    `guide_done` TINYINT(1) NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_ulb_rank` (`act_id`, `total_score`),
    KEY `idx_ulb_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 3069 FightBossActivity (玩具大冒险 / 打 Boss 运营活动, 930220-930226 & 90228-90229)
-- Stores active boss type (1=Normal, 2=Super), boss1 remaining HP, defeated stage count,
-- attack counts, lucky free attacks, total & daily scores, everyday reward claim date,
-- airdrop pool score, airdrop & reward logs JSON, and sequential gift claimed bitmask.
CREATE TABLE IF NOT EXISTS `user_fight_boss` (
    `user_id` BIGINT NOT NULL,
    `act_id` BIGINT NOT NULL DEFAULT 3069001,
    `boss_id` TINYINT NOT NULL DEFAULT 1 COMMENT '1=Normal, 2=Super',
    `boss1_hp` INT NOT NULL DEFAULT 100,
    `boss_stage` INT NOT NULL DEFAULT 1,
    `total_atk_times` INT NOT NULL DEFAULT 0,
    `left_free_time` INT NOT NULL DEFAULT 0,
    `personal_score` BIGINT NOT NULL DEFAULT 0,
    `day_score` INT NOT NULL DEFAULT 0,
    `day_score_date` VARCHAR(16) NOT NULL DEFAULT '',
    `everyday_reward_date` VARCHAR(16) NOT NULL DEFAULT '',
    `airdrop_score` INT NOT NULL DEFAULT 100,
    `airdrop_count` INT NOT NULL DEFAULT 0,
    `gift_claimed_mask` BIGINT NOT NULL DEFAULT 0,
    `airdrop_logs_json` MEDIUMTEXT,
    `reward_logs_json` MEDIUMTEXT,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_ufb_rank` (`act_id`, `personal_score`),
    KEY `idx_ufb_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `schema_migrations` (`version`, `description`)
VALUES ('V017', 'AOZ 1.3.885 Phase 4 Batch 5 GameplayA: ShootTarget (3098), LockBox (3079), FightBossActivity (3069)');

-- AOZ 1.3.885 Phase 2 Migration V013: Warplane Skin (68616195 幻彩星梭) & Warplane Equipment (6 parts + 18 skills)
-- Tables:
--   1. doomsday_game1.user_fighter_skin        (per-fighter skin star level & wearing state, RPC 62010/62011, view f_s_s)
--   2. doomsday_game1.user_fighter_equip       (per-fighter unlocked equip instances & levels 0..54, RPC 62012, view f_e_s)
--   3. doomsday_game1.user_fighter_equip_skill (per-user unlocked equip skill levels 0..29, RPC 62013, view f_es_e)
-- Idempotent & safe to re-run on doomsday_game1.

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version` VARCHAR(32) NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_fighter_skin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `fighter_id` BIGINT NOT NULL,
    `skin_gid` INT NOT NULL,
    `level` INT NOT NULL DEFAULT 0 COMMENT '0-based star level (0..15)',
    `wearing` TINYINT NOT NULL DEFAULT 0 COMMENT '1=currently worn on this fighter',
    `updated_at` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_fighter_skin` (`user_id`, `fighter_id`, `skin_gid`),
    KEY `idx_user_fighter_skin_user` (`user_id`),
    KEY `idx_user_fighter_skin_fighter` (`user_id`, `fighter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_fighter_equip` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `fighter_id` BIGINT NOT NULL,
    `equip_gid` INT NOT NULL COMMENT '101580802..101580807',
    `level` INT NOT NULL DEFAULT 0 COMMENT '0-based level (0..54, UI displays lv+1)',
    `locked` TINYINT NOT NULL DEFAULT 0 COMMENT '0=active, 1=locked/deleted',
    `updated_at` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_fighter_equip` (`user_id`, `fighter_id`, `equip_gid`),
    KEY `idx_user_fighter_equip_user` (`user_id`),
    KEY `idx_user_fighter_equip_fighter` (`user_id`, `fighter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_fighter_equip_skill` (
    `user_id` BIGINT NOT NULL,
    `skill_gid` INT NOT NULL COMMENT '101646338..101646343 active, 84148226..84148237 passive',
    `level` INT NOT NULL DEFAULT 0 COMMENT '0-based level (0..29, UI displays lv+1)',
    `locked` TINYINT NOT NULL DEFAULT 0 COMMENT '0=active, 1=locked/deleted',
    `updated_at` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`, `skill_gid`),
    KEY `idx_user_fighter_equip_skill_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `doomsday_game1`.`schema_migrations` (`version`, `description`) VALUES
    ('V013', 'AOZ 1.3.885 Warplane Skin (68616195) & Equipment (6 eqp + 18 eqp_sk): user_fighter_skin, user_fighter_equip, user_fighter_equip_skill');

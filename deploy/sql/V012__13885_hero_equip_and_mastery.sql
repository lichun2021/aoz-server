-- ============================================================================
-- V012: AOZ 1.3.885 Hero Exclusive Equipment & Mastery (RPC 10080-10083)
-- Idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS doomsday_game1.user_hero_equip (
    user_id    BIGINT  NOT NULL,
    hero_gid   INT     NOT NULL,
    equip_gid  INT     NOT NULL,
    slot_type  TINYINT NOT NULL DEFAULT 1 COMMENT '1=Weapon, 2=Accessory',
    level      INT     NOT NULL DEFAULT 0 COMMENT '0=unactivated, 1..30',
    updated_at BIGINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (user_id, hero_gid, equip_gid),
    KEY idx_user_hero_equip_user (user_id),
    KEY idx_user_hero_equip_hero (user_id, hero_gid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS doomsday_game1.user_hero_equip_mastery (
    user_id     BIGINT NOT NULL,
    hero_gid    INT    NOT NULL,
    equip_gid   INT    NOT NULL,
    mastery_gid INT    NOT NULL,
    level       INT    NOT NULL DEFAULT 0 COMMENT '0=unactivated, 1..15',
    updated_at  BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (user_id, hero_gid, equip_gid, mastery_gid),
    KEY idx_user_hero_mastery_user (user_id),
    KEY idx_user_hero_mastery_equip (user_id, hero_gid, equip_gid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO doomsday_game1.schema_migrations (version, description)
VALUES ('V012', 'AOZ 1.3.885 Hero Exclusive Equipment & Mastery (10080-10083)');

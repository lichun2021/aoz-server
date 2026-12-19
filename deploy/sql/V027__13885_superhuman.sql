-- ============================================================================
-- AOZ 1.3.885 SuperHuman Migration (V027):
--   SuperHuman (940001~940006): ChangeName / Active / AddXp / Advance / SkillUpgrade / Share
--   100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_superhuman` (
    `user_id`      BIGINT        NOT NULL,
    `wty`          INT           NOT NULL DEFAULT 68 COMMENT 'SuperHuman warrior/hero type (68)',
    `gid`          INT           NOT NULL DEFAULT 33620688 COMMENT 'Current level GID (33620688..33620742)',
    `name`         VARCHAR(64)   NOT NULL DEFAULT 'SuperHuman',
    `active`       TINYINT(1)    NOT NULL DEFAULT 0,
    `level`        INT           NOT NULL DEFAULT 0 COMMENT '0..54 per super_hu_confs.lvl',
    `exp`          INT           NOT NULL DEFAULT 0,
    `adv_level`    INT           NOT NULL DEFAULT 0 COMMENT '0..7 per super_hu_confs.adv',
    `adv_rank`     INT           NOT NULL DEFAULT 0 COMMENT '0..10 sub-rank within adv_level',
    `fight_power`  INT           NOT NULL DEFAULT 0,
    `skills_json`  VARCHAR(2048) NOT NULL DEFAULT '{}' COMMENT 'Map<skillGid, level>',
    `share_count`  INT           NOT NULL DEFAULT 0,
    `updated_at`   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `wty`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES ('V027', '13885 SuperHuman (940001~940006): ChangeName, Active, AddXp, Advance, SkillUpgrade, Share')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);

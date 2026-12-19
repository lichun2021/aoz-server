-- ============================================================================
-- AOZ 1.3.885 Phase 4 Migration (V025):
--   Dr. BuLang Pack / CollectHeroPackageReward (61559) & PaymentType Dr_BuLangPack (91)
--   WorldBoss Damage Milestone Reward (71033)
--   DungeonExplorer Cached Layer Sync (73033)
--   Phase 4 Misc State: ConfirmAgeVerify (100067), PowerReminderTime (972001),
--     GroupPurchasingIndividualPopup (920021), ThirdAnniversaryShowAnimation (892506)
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. Dr. BuLang Pack / AdjutantEvolution HeroTopup ladder state (61559 & PaymentType=91)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase4_dr_bulang_pack` (
    `user_id`      BIGINT      NOT NULL,
    `claimed_mask` INT         NOT NULL DEFAULT 0 COMMENT 'Bitmask of claimed/bought tiers (bit (index-1) for index 1..6)',
    `updated_at`   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. WorldBoss Damage Milestone state (71033 + QueryUserWorldBoss maxd/miles)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase4_worldboss_milestone` (
    `user_id`      BIGINT      NOT NULL,
    `act_type`     INT         NOT NULL COMMENT '3001=WorldBoss(Queen), 3008=WorldBossNew(IronFist)',
    `max_damage`   BIGINT      NOT NULL DEFAULT 0 COMMENT 'Historical max single-round damage',
    `claimed_mask` INT         NOT NULL DEFAULT 0 COMMENT 'Bitmask of claimed milestone IDs (bit (id-1))',
    `updated_at`   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. DungeonExplorer Layer Sync state (73033 SyncDungeonExplorerLayerData)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase4_dungeon_sync` (
    `user_id`        BIGINT       NOT NULL,
    `last_ops_json`  VARCHAR(2048) NOT NULL DEFAULT '[]' COMMENT 'Last synced DECacheOperation integer list',
    `total_synced`   INT          NOT NULL DEFAULT 0 COMMENT 'Cumulative synced cell operations',
    `updated_at`     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Phase 4 Misc State: AgeVerify(100067), PowerReminderTime(972001),
--    GroupPurchasingIndividualPopup(920021), ThirdAnniversaryShowAnimation(892506)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase4_misc_state` (
    `user_id`                  BIGINT       NOT NULL,
    `age_verified`             TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '100067 ConfirmAgeVerify completed',
    `power_reminder_time_ms`   BIGINT       NOT NULL DEFAULT 0 COMMENT '972001 pwr_rt suppress power tip until ms',
    `group_buy_popup_act_id`   BIGINT       NOT NULL DEFAULT 0 COMMENT '920021 group purchasing act_id for popup flag',
    `group_buy_popup_shown`    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '920021 i_p personal popup shown flag',
    `shown_anim_act_ids_json`  VARCHAR(512) NOT NULL DEFAULT '[]' COMMENT '892506 ThirdAnniversary shown animation act IDs',
    `updated_at`               TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES ('V025', '13885 Phase 4: DrBuLangPack(61559/Pay91), WorldBossMilestone(71033), DungeonSync(73033), GroupBuyPopup(920021), ActivityPocket(730202/730203), GVGRank(72306), ParamountSkill(91024), Misc(100067/800026/840009/860251/892506/971154/972001)')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);

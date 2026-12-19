-- ============================================================================
-- AOZ 1.3.885 Phase 2 Migration (V023):
--   Social 2.0 / FreeShield / ClaimAllWeekCard / WeekCardFreeReward /
--   AutoJoinRally / AllianceContribute / AllianceBountyPop / ValleyBattleItem /
--   Paramount / SkillItemLog / GiftPackMilestone / CatchFishStar / ForceMail
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. FreeShield (10055/10056), WeekCardFreeReward (10091), AllianceBountyPop (892125),
--    SkillItemLog (900005), GiftPackMilestone (971420), CatchFishStar (61527/61528)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase2_city_state` (
    `user_id`                       BIGINT        NOT NULL,
    `free_shield_count`             INT           NOT NULL DEFAULT 3       COMMENT 'Current available free shield charges',
    `free_shield_max`               INT           NOT NULL DEFAULT 3       COMMENT 'Max free shield charges',
    `free_shield_last_recover_ms`   BIGINT        NOT NULL DEFAULT 0       COMMENT 'Last free shield charge recovery timestamp (ms)',
    `weekcard_free_claim_date`      VARCHAR(16)   NOT NULL DEFAULT ''      COMMENT 'UTC YYYY-MM-DD of last daily free weekcard reward claim',
    `giftpack_ms_score`             INT           NOT NULL DEFAULT 0       COMMENT 'Daily giftpack milestone score (giftp_m)',
    `giftpack_ms_claimed_json`      VARCHAR(512)  NOT NULL DEFAULT '[]'    COMMENT 'Claimed giftpack milestone IDs (giftp_r)',
    `bounty_pop_date`               VARCHAR(16)   NOT NULL DEFAULT ''      COMMENT 'UTC YYYY-MM-DD of last AllianceBounty pop panel',
    `bounty_pop_count`              INT           NOT NULL DEFAULT 0       COMMENT 'Total AllianceBounty pop panel views',
    `skill_logs_json`               MEDIUMTEXT                             COMMENT 'JSON array of [gid, level, timeMs] triples for active skills',
    `item_logs_json`                MEDIUMTEXT                             COMMENT 'JSON array of [gid, level, timeMs] triples for city buff items',
    `fish_star_ach_claimed_json`    VARCHAR(512)  NOT NULL DEFAULT '[]'    COMMENT 'Claimed fishing collection star achievement thresholds',
    `fish_star_reward_claimed_json` VARCHAR(1024) NOT NULL DEFAULT '[]'    COMMENT 'Claimed fishing star reward fish IDs',
    `updated_at`                    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_up2_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. AutoJoinRally (20046/20047)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_auto_join_rally` (
    `user_id`          BIGINT        NOT NULL,
    `is_open`          TINYINT(1)    NOT NULL DEFAULT 0     COMMENT 'i_o / aj_o: auto join rally enabled',
    `end_time_sec`     BIGINT        NOT NULL DEFAULT 0     COMMENT 'et / aj_et: auto join rally expiration epoch sec',
    `ab_use_auto`      TINYINT(1)    NOT NULL DEFAULT 1     COMMENT 'ArtifactBoss use auto troop',
    `ab_join`          TINYINT(1)    NOT NULL DEFAULT 1     COMMENT 'ArtifactBoss join enabled',
    `ab_soldiers`      VARCHAR(1024) NOT NULL DEFAULT ''    COMMENT 'ArtifactBoss soldier map string',
    `ab_fighter_id`    INT           NOT NULL DEFAULT -1    COMMENT 'ArtifactBoss warplane id (-1 unset)',
    `ab_level`         INT           NOT NULL DEFAULT 1     COMMENT 'ArtifactBoss min level',
    `ab_left_count`    INT           NOT NULL DEFAULT 5     COMMENT 'ArtifactBoss remaining auto joins',
    `ab_max_count`     INT           NOT NULL DEFAULT 5     COMMENT 'ArtifactBoss max auto joins',
    `r_use_auto`       TINYINT(1)    NOT NULL DEFAULT 1     COMMENT 'Ruins use auto troop',
    `r_join`           TINYINT(1)    NOT NULL DEFAULT 1     COMMENT 'Ruins join enabled',
    `r_soldiers`       VARCHAR(1024) NOT NULL DEFAULT ''    COMMENT 'Ruins soldier map string',
    `r_fighter_id`     INT           NOT NULL DEFAULT -1    COMMENT 'Ruins warplane id (-1 unset)',
    `r_left_count`     INT           NOT NULL DEFAULT 10    COMMENT 'Ruins remaining auto joins',
    `r_max_count`      INT           NOT NULL DEFAULT 10    COMMENT 'Ruins max auto joins',
    `updated_at`       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_uajr_open` (`is_open`, `end_time_sec`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Alliance Contribute Statistics (30073/30074/30075)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`alliance_contribute_record` (
    `id`             BIGINT      NOT NULL AUTO_INCREMENT,
    `alliance_id`    BIGINT      NOT NULL,
    `contrib_type`   INT         NOT NULL COMMENT '1..9 matching FullPanel_Alli_Contribution TypeTextTable',
    `year_val`       INT         NOT NULL,
    `month_val`      INT         NOT NULL,
    `record_time_ms` BIGINT      NOT NULL,
    `alli_rank`      INT         NOT NULL DEFAULT 1,
    `alli_score`     BIGINT      NOT NULL DEFAULT 0,
    `join_count`     INT         NOT NULL DEFAULT 0,
    `members_json`   MEDIUMTEXT           COMMENT 'JSON array of {uid, score, joined}',
    `updated_at`     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_acr_alli_ym` (`alliance_id`, `year_val`, `month_val`, `contrib_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Kingdom Paramount (91023)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`kingdom_paramount_state` (
    `server_id`      INT       NOT NULL,
    `user_id`        BIGINT    NOT NULL DEFAULT 0,
    `appointed_by`   BIGINT    NOT NULL DEFAULT 0,
    `start_time_ms`  BIGINT    NOT NULL DEFAULT 0,
    `end_time_ms`    BIGINT    NOT NULL DEFAULT 0,
    `skill_start_ms` BIGINT    NOT NULL DEFAULT 0,
    `skill_end_ms`   BIGINT    NOT NULL DEFAULT 0,
    `skill_cd_end_ms` BIGINT   NOT NULL DEFAULT 0,
    `updated_at`     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. GVG ValleyUserBattleItem (910046)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_valley_battle_item_state` (
    `user_id`       BIGINT     NOT NULL,
    `war_id`        BIGINT     NOT NULL DEFAULT 0,
    `revive_count`  INT        NOT NULL DEFAULT 0,
    `temp_revived`  TINYINT(1) NOT NULL DEFAULT 0,
    `last_item_id`  INT        NOT NULL DEFAULT 0,
    `updated_at`    TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `war_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. ForceMail Sync Ack (10090) & ConfirmDeleteMails (50006)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_force_mail_ack` (
    `user_id`    BIGINT    NOT NULL,
    `mail_id`    BIGINT    NOT NULL,
    `server_id`  INT       NOT NULL DEFAULT 1,
    `acked_at`   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `mail_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES (
    'V023',
    'AOZ 1.3.885 Phase 2: FreeShield, WeekCardFree, AutoJoinRally, AllianceContribute, BountyPop, ValleyBattleItem, Paramount, SkillItemLog, GiftPackMilestone, CatchFishStar, ForceMail'
);

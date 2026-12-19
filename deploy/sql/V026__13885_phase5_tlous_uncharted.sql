-- ============================================================================
-- AOZ 1.3.885 Phase 5 Migration (V026):
--   Uncharted 2.0 / TLOUS / TLOZ / TLOUSUncharted / TLOZHero / TowerDefence 2.0
--   1. DirectFinishStageTask (810042) persistence & anti-duplicate reward table
--   2. RemoveMoveFigureNew (810065) & ViewUser.m_f_n dynamic icon NEW badge state
--   3. UnchartedTalent (PaymentType=62) sandbox payment & super talent unlock audit
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. DirectFinishStageTask (810042) direct completion persistence
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase5_stage_direct` (
    `user_id`      BIGINT      NOT NULL,
    `task_id`      INT         NOT NULL COMMENT 'Stage task id (or TLOZ direct trigger id=1)',
    `group_id`     INT         NOT NULL DEFAULT 1 COMMENT 'Stage task group id',
    `rewarded`     TINYINT(1)  NOT NULL DEFAULT 1 COMMENT '1=rewards granted via RewardService',
    `finished_at`  BIGINT      NOT NULL DEFAULT 0 COMMENT 'Completion epoch seconds',
    `updated_at`   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. RemoveMoveFigureNew (810065) & ViewUser.m_f_n dynamic icon NEW badge state
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase5_move_figure_new` (
    `user_id`            BIGINT        NOT NULL,
    `active_gids_json`   VARCHAR(1024) NOT NULL DEFAULT '[]' COMMENT 'Current m_f_n dynamic icon NEW gids list',
    `removed_gids_json`  VARCHAR(1024) NOT NULL DEFAULT '[]' COMMENT 'Historical removed gids via 810065',
    `updated_at`         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. UnchartedTalent (PaymentType=62) sandbox payment & super talent unlock state
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_phase5_uncharted_talent_pay` (
    `user_id`         BIGINT        NOT NULL,
    `talent_id`       INT           NOT NULL COMMENT 'Super talent id (3001..3005 in minigame_genius.xml)',
    `pay_gid`         INT           NOT NULL DEFAULT 62001 COMMENT 'Purchased payment GID (62 / 62001..62005 / 134227221..134227285)',
    `purchase_count`  INT           NOT NULL DEFAULT 1 COMMENT 'Total sandbox purchases for this talent',
    `last_order_id`   VARCHAR(128)  NOT NULL DEFAULT '' COMMENT 'Last fulfilled orderId',
    `updated_at`      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `talent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES ('V026', '13885 Phase 5: DirectFinishStageTask(810042), RemoveMoveFigureNew(810065), UnchartedTalent(Pay62), TLOUS/TLOZ/Uncharted/TD2.0 Conf & ViewUser alignment')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);

-- ============================================================================
-- AOZ 1.3.885 Phase 5 Wave 5.3B Migration (V022)
-- Module:
--   3094 MatchWar / MW (绝境战场, 61 RPCs: 930500-930570):
--     doomsday_game1.user_match_war
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3094 MatchWar / MW (绝境战场, 61 RPCs: 930500-930570)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_match_war` (
    `user_id`                  BIGINT        NOT NULL,
    `act_id`                   BIGINT        NOT NULL DEFAULT 3094001,
    `season_id`                INT           NOT NULL DEFAULT 1       COMMENT 'Current MatchWar season id',
    `round_id`                 INT           NOT NULL DEFAULT 1       COMMENT 'Current MatchWar round id',
    `ladder_score`             INT           NOT NULL DEFAULT 1250    COMMENT 'ls: current ladder rank score',
    `max_ladder_score`         INT           NOT NULL DEFAULT 1250    COMMENT 'mls: season highest ladder score',
    `power_score`              INT           NOT NULL DEFAULT 6500    COMMENT 'pws: matchmaking power score',
    `win_count`                INT           NOT NULL DEFAULT 2       COMMENT 'Total wins in current round',
    `match_count`              INT           NOT NULL DEFAULT 3       COMMENT 'Total matches completed in current round',
    `battle_score`             BIGINT        NOT NULL DEFAULT 3600    COMMENT 'Cumulative personal battle score in current round/match',
    `pre_soldiers_json`        VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'pre_s: JSON map {"warriorGid":count} pre-set troop outside war',
    `pre_fighter_id`           BIGINT        NOT NULL DEFAULT 0       COMMENT 'pre_f: pre-set warplane fighter id',
    `battle_soldiers_json`     VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'In-war active troop soldiers {"warriorGid":count}',
    `battle_wounded_json`      VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'In-war wounded soldiers {"warriorGid":count}',
    `battle_treatment_json`    VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'In-war healing soldiers {"warriorGid":count}',
    `treatment_end_time`       BIGINT        NOT NULL DEFAULT 0       COMMENT 'Hospital healing completion timestamp (sec)',
    `battle_fighter_id`        BIGINT        NOT NULL DEFAULT 0       COMMENT 'In-war selected fighter id',
    `troop_node_id`            BIGINT        NOT NULL DEFAULT 1       COMMENT 'Current/target node id for player troop (1=self base)',
    `troop_from_node_id`       BIGINT        NOT NULL DEFAULT 1       COMMENT 'Origin node id for player troop',
    `troop_state`              TINYINT       NOT NULL DEFAULT 2       COMMENT '0=NoArmy,1=InMarch,2=InNode,3=InBattle,4=WaitEnd,5=WaitAttack',
    `troop_march_end_time`     BIGINT        NOT NULL DEFAULT 0       COMMENT 'March arrival timestamp (sec)',
    `troop_march_total_sec`    INT           NOT NULL DEFAULT 0       COMMENT 'March total duration (sec)',
    `troop_withdraw`           TINYINT(1)    NOT NULL DEFAULT 0       COMMENT '1=returning to base',
    `troop_items_json`         VARCHAR(512)  NOT NULL DEFAULT '[]'    COMMENT 'JSON array of active tactical item GIDs attached to troop',
    `back_home_count`          INT           NOT NULL DEFAULT 0       COMMENT 'Count of MWBackHome calls in current war',
    `pvp_in_queue`             TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'inQ: solo queue matching state',
    `pvp_queue_enter_ms`       BIGINT        NOT NULL DEFAULT 0       COMMENT 'Timestamp when entered match queue (ms)',
    `pvp_team_id`              BIGINT        NOT NULL DEFAULT 0       COMMENT 'tid: current PVP team id (0=none)',
    `pvp_is_leader`            TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'ldr: 1=team leader',
    `pvp_team_matching`        TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'isM: team matching state',
    `pvp_team_members_json`    MEDIUMTEXT                             COMMENT 'JSON array of team members [{uid,name,sid,power,ps,leader,asn,icon}]',
    `has_war`                  TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'hW: 1=matched battle active',
    `joined_war`               TINYINT(1)    NOT NULL DEFAULT 0       COMMENT '1=entered battle map',
    `current_war_id`           BIGINT        NOT NULL DEFAULT 0       COMMENT 'Current battle instance id',
    `war_start_time`           BIGINT        NOT NULL DEFAULT 0       COMMENT 'Current battle start time (sec)',
    `war_end_time`             BIGINT        NOT NULL DEFAULT 0       COMMENT 'wet: current battle end time (sec)',
    `auto_marching`            TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'auto: 1=auto-march hosting active',
    `auto_march_enter_ms`      BIGINT        NOT NULL DEFAULT 0       COMMENT 'enter_t: auto-march enter timestamp (ms)',
    `auto_march_total_ms`      BIGINT        NOT NULL DEFAULT 0       COMMENT 'total: cumulative auto-march duration (ms)',
    `invites_json`             MEDIUMTEXT                             COMMENT 'JSON array of received team invite records',
    `has_unread_invite`        TINYINT(1)    NOT NULL DEFAULT 1       COMMENT 'invU: 1=unread team invites available',
    `pvp_records_json`         MEDIUMTEXT                             COMMENT 'JSON array of historical PVP match records (max 20)',
    `bp_score`                 INT           NOT NULL DEFAULT 450     COMMENT 'BP total cumulative score',
    `bp_buy_score`             INT           NOT NULL DEFAULT 0       COMMENT 'BP purchased score',
    `bp_match_score`           INT           NOT NULL DEFAULT 200     COMMENT 'BP score from completed matches',
    `bp_fight_score`           INT           NOT NULL DEFAULT 250     COMMENT 'BP score from battle points',
    `bp_unlocked`              TINYINT(1)    NOT NULL DEFAULT 1       COMMENT 'ul: 1=premium BP unlocked',
    `bp_free_claimed_mask`     BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed free BP levels (bit lv-1)',
    `bp_paid_claimed_mask`     BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed paid BP levels (bit lv-1)',
    `season_claimed_mask`      BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed season ladder reward stages (bit stageId-1)',
    `task_progress_json`       VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"taskConfId":progress}',
    `task_claimed_mask`        INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed personal tasks (bit id-1)',
    `pay_mile_score`           INT           NOT NULL DEFAULT 300     COMMENT 'p_s: payment milestone cumulative score',
    `pay_mile_claimed_mask`    INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed payment milestones (bit stageId-1)',
    `stage_goal_claimed_mask`  INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed battle stage goals',
    `coins`                    INT           NOT NULL DEFAULT 500     COMMENT 'Internal MatchWarCoin (67240504) balance fallback',
    `item_bag_json`            VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"itemGid":count} tactical item storage',
    `item_buy_count_json`      VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"itemGid":buyCount}',
    `item_use_count_json`      VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"itemGid":useCount}',
    `unlocked_emojis_json`     VARCHAR(256)  NOT NULL DEFAULT '[1,2]' COMMENT 'JSON array of unlocked emoji IDs (1..6)',
    `map_nodes_json`           MEDIUMTEXT                             COMMENT 'JSON array of in-war map node states (9 nodes)',
    `chat_history_json`        MEDIUMTEXT                             COMMENT 'JSON array of in-war battle chat messages (max 30)',
    `team1_score`              INT           NOT NULL DEFAULT 1200    COMMENT 'Blue team (self camp) live battle score',
    `team2_score`              INT           NOT NULL DEFAULT 950     COMMENT 'Red team (enemy camp) live battle score',
    `updated_at`               TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_umw_ladder` (`act_id`, `ladder_score`),
    KEY `idx_umw_battle_score` (`act_id`, `battle_score`),
    KEY `idx_umw_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES (
    'V022',
    'AOZ 1.3.885 Phase 5 Wave 5.3B: 3094 MatchWar / MW (61 RPCs: 930500-930570)'
);

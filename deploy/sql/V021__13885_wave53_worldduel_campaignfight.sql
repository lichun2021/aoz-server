-- ============================================================================
-- AOZ 1.3.885 Phase 5 Wave 5.3A Migration (V021)
-- Modules (2 cross-server mega-warfare activities, single-server closed loop):
--   1. 3087 WorldDuel / DW (世界对决, 15 RPCs: 971180-971195):
--        doomsday_game1.user_world_duel
--   2. 3075 CampaignFight / CW (阵营对抗/荒原对决, 41 RPCs: 930440-930498):
--        doomsday_game1.user_campaign_fight
-- 100% idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. 3087 WorldDuel / DW (世界对决, 15 RPCs: 971180-971195)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_world_duel` (
    `user_id`                BIGINT        NOT NULL,
    `act_id`                 BIGINT        NOT NULL DEFAULT 3087001,
    `status`                 TINYINT       NOT NULL DEFAULT 3       COMMENT 'DWState: 1=Preview,2..6=GroupDay1..5,7=Break,8..11=FinalDay1..4,12=EndView (3=GroupDay2 active + yesterday report unlocked)',
    `qualify`                TINYINT(1)    NOT NULL DEFAULT 1       COMMENT 'qu: 1=qualified to participate',
    `need_guide`             TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'n_g: 0=guide completed, 1=force guide active',
    `my_score`               BIGINT        NOT NULL DEFAULT 2400    COMMENT 'Cumulative personal season score',
    `today_max_score`        INT           NOT NULL DEFAULT 1200    COMMENT 'm_s: today max PVE score for daily status reward',
    `wave`                   INT           NOT NULL DEFAULT 2       COMMENT 'Today max defeated PVE enemy waves (0..5)',
    `pve_fight_count`        INT           NOT NULL DEFAULT 0       COMMENT 'p_f_c: today PVE fight count (0=next fight free)',
    `fighter_id`             BIGINT        NOT NULL DEFAULT 0       COMMENT 'f_id: selected warplane fighter id',
    `soldiers_json`          VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"warriorGid":count} mirror troops',
    `buff_grids_json`        MEDIUMTEXT                             COMMENT 'JSON array of 12 buff grid slots (item/lock/lockType/unlockTime)',
    `buff_draw_count`        INT           NOT NULL DEFAULT 0       COMMENT 'd_c: buff draw counter',
    `buff_free_draw_count`   INT           NOT NULL DEFAULT 3       COMMENT 'f_d_c: remaining free buff draws',
    `coins`                  INT           NOT NULL DEFAULT 500     COMMENT 'Internal WorldDuel coin (67240468) balance',
    `daily_claimed_mask`     INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed daily score reward tiers',
    `win_reward_status`      TINYINT       NOT NULL DEFAULT 1       COMMENT 'w_r_st: 0=locked, 1=claimable, 2=claimed',
    `lose_reward_status`     TINYINT       NOT NULL DEFAULT 0       COMMENT 'l_r_st: 0=locked, 1=claimable, 2=claimed',
    `charge_item_count`      INT           NOT NULL DEFAULT 300     COMMENT 'c_i_c: cumulative recharge item count',
    `acc_claimed_mask`       INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed accumulate reward ids',
    `bp_exp`                 INT           NOT NULL DEFAULT 250     COMMENT 'BattlePass cumulative exp',
    `bp_unlocked`            TINYINT(1)    NOT NULL DEFAULT 1       COMMENT 'b_bp: 1=high BP tier unlocked',
    `bp_claimed_mask`        BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed BP levels (bit level-1)',
    `bp_task_progress_json`  VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"taskId":progress}',
    `bp_task_claimed_mask`   INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed BP task ids',
    `bp_gacha_left`          INT           NOT NULL DEFAULT 2       COMMENT 'g_r_c: remaining max-level BP gacha draws',
    `pve_mails_json`         MEDIUMTEXT                             COMMENT 'JSON array of PVE battle mail records (max 20)',
    `updated_at`             TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_uwd_score` (`act_id`, `my_score`),
    KEY `idx_uwd_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 3075 CampaignFight / CW (阵营对抗/荒原对决, 41 RPCs: 930440-930498)
CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_campaign_fight` (
    `user_id`                BIGINT        NOT NULL,
    `act_id`                 BIGINT        NOT NULL DEFAULT 3075001,
    `alliance_id`            BIGINT        NOT NULL DEFAULT 0       COMMENT 'Snapshot of user alliance id (0=solo fallback)',
    `season_id`              INT           NOT NULL DEFAULT 1       COMMENT 'Current season number',
    `round_id`               INT           NOT NULL DEFAULT 2       COMMENT 'Current round number (2=has round 1 history + active round 2)',
    `camp_id`                TINYINT       NOT NULL DEFAULT 1       COMMENT '1=SkyLeague (天空联盟), 2=SunEmpire (圣辉帝国)',
    `group_id`               INT           NOT NULL DEFAULT 1       COMMENT 'Division group id (1..3)',
    `joined`                 TINYINT(1)    NOT NULL DEFAULT 0       COMMENT '1=joined current round battlefield',
    `in_battlefield`         TINYINT(1)    NOT NULL DEFAULT 0       COMMENT '1=currently viewing battlefield scene',
    `first_time_choose`      TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'ch_t: 1=manual battle time already selected',
    `choose_time_1`          TINYINT       NOT NULL DEFAULT 0       COMMENT 'Primary battle time slot index (0..2)',
    `choose_time_2`          TINYINT       NOT NULL DEFAULT 1       COMMENT 'Secondary battle time slot index (0..2)',
    `allocate_tip`           TINYINT(1)    NOT NULL DEFAULT 0       COMMENT 'cw_g_tip: 1=show camp allocation popup',
    `cur_node_id`            INT           NOT NULL DEFAULT 1       COMMENT 'Current node id of player troop (1=self base)',
    `from_node_id`           INT           NOT NULL DEFAULT 1       COMMENT 'Origin node id of last troop movement',
    `troop_state`            TINYINT       NOT NULL DEFAULT 2       COMMENT '0=NoArmy,1=InMarch,2=InNode,3=InBattle,4=WaitEnd,5=WaitAttack',
    `troop_march_end_time`   BIGINT        NOT NULL DEFAULT 0       COMMENT 'March arrival epoch seconds (0=arrived)',
    `troop_id`               BIGINT        NOT NULL DEFAULT 0       COMMENT 'Active troop id',
    `fighter_id`             BIGINT        NOT NULL DEFAULT 0       COMMENT 'Selected warplane fighter id',
    `troop_items_json`       VARCHAR(512)  NOT NULL DEFAULT '[]'    COMMENT 'JSON array of equipped battle item GIDs',
    `all_soldiers_json`      VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"warriorGid":count} total brought troops',
    `cur_soldiers_json`      VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"warriorGid":count} active deployed troop',
    `wounded_json`           VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"warriorGid":count} wounded hospital troops',
    `treating_json`          VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"warriorGid":count} currently healing troops',
    `treat_end_time`         BIGINT        NOT NULL DEFAULT 0       COMMENT 'Hospital heal finish epoch seconds',
    `nodes_state_json`       MEDIUMTEXT                             COMMENT 'JSON array of 21 battlefield node states',
    `item_bag_json`          VARCHAR(1024) NOT NULL DEFAULT '{}'    COMMENT 'JSON map {"itemGid":{"c":cnt,"b":buyCnt,"u":useCnt}} for 553648130..553648135',
    `coins`                  INT           NOT NULL DEFAULT 500     COMMENT 'Internal CampaignFightCoin (67240445) fallback balance',
    `inspire_count`          INT           NOT NULL DEFAULT 2       COMMENT 'Alliance inspire level count (0..20)',
    `inspire_record`         VARCHAR(2048) NOT NULL DEFAULT ''      COMMENT 'Comma-separated "name,cost,..." inspire log',
    `item_score`             INT           NOT NULL DEFAULT 420     COMMENT 'is: item usage exploit score',
    `kill_score`             INT           NOT NULL DEFAULT 1180    COMMENT 'ks: soldier kill exploit score',
    `inspire_score`          INT           NOT NULL DEFAULT 300     COMMENT 'inss: inspire exploit score',
    `total_score`            INT           NOT NULL DEFAULT 1900    COMMENT 's: total personal exploit score (peerage tier)',
    `battle_score`           INT           NOT NULL DEFAULT 1500    COMMENT 'u_s: current match personal exploit score',
    `stage_claimed_mask`     INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed CWQueryStage/CWRewardStage goals',
    `pay_score`              INT           NOT NULL DEFAULT 300     COMMENT 'Cumulative recharge score',
    `pay_claimed_mask`       INT           NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed CWPayScoreReward stages',
    `bp_stage_pay`           TINYINT       NOT NULL DEFAULT 2       COMMENT 'ps: BP unlocked tier (0=free,1=tier1,2=tier2)',
    `bp_score`               INT           NOT NULL DEFAULT 350     COMMENT 's: BP cumulative score',
    `bp_claimed_free_mask`   BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed free BP levels',
    `bp_claimed_p1_mask`     BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed paid1 BP levels',
    `bp_claimed_p2_mask`     BIGINT        NOT NULL DEFAULT 0       COMMENT 'Bitmask of claimed paid2 BP levels',
    `back_home_count`        INT           NOT NULL DEFAULT 0       COMMENT 'Count of back-home recalls (determines mojo cost rbp)',
    `updated_at`             TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `act_id`),
    KEY `idx_ucf_score` (`act_id`, `total_score`),
    KEY `idx_ucf_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES (
    'V021',
    'AOZ 1.3.885 Phase 5 Wave 5.3A: WorldDuel/DW (3087, 15 RPCs) & CampaignFight/CW (3075, 41 RPCs)'
);

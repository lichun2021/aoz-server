-- ============================================================================
-- AOZ 1.3.885 Phase 3 Batch 4 Shops & RedPacket Migration (V016)
-- Modules:
--   1. 3072 MysteryShop (930330-930333): user_mystery_shop
--   2. 3108 CommExchange (970618-970619): user_comm_exchange
--   3. 1059 StoredValue / NewServerRecharge (830011-830012): user_stored_value
--   4. 3088 RedPacket / 3099 CommonWindow / 3056 CommonPopPanel /
--      1096 ExpeditionPrepare / 3059 UnchartedMonthlyAct: user_batch4_pop_log
-- Idempotent & safe to re-run on doomsday_game1.
-- ============================================================================

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`schema_migrations` (
    `version`     VARCHAR(32)  NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `applied_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_mystery_shop` (
    `user_id`            BIGINT        NOT NULL,
    `bought_counts_json` VARCHAR(2048) NOT NULL DEFAULT '{}' COMMENT 'JSON map: {"itemId": boughtCount}',
    `total_spend`        INT           NOT NULL DEFAULT 0    COMMENT 'Cumulative spend/milestone points (mc)',
    `stage_claimed_mask` INT           NOT NULL DEFAULT 0    COMMENT 'Bitmask of claimed milestone stages',
    `refresh_at`         BIGINT        NOT NULL DEFAULT 0    COMMENT 'Epoch seconds of last shop refresh/init',
    `updated_at`         BIGINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`),
    KEY `idx_ums_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_comm_exchange` (
    `user_id`              BIGINT        NOT NULL,
    `exchange_counts_json` VARCHAR(2048) NOT NULL DEFAULT '{}' COMMENT 'JSON map: {"confId": boughtCount}',
    `updated_at`           BIGINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`),
    KEY `idx_uce_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_stored_value` (
    `user_id`             BIGINT NOT NULL,
    `recharged_gold`      INT    NOT NULL DEFAULT 0 COMMENT 'Cumulative recharged gold for NewServerRecharge tiers',
    `claimed_orders_mask` INT    NOT NULL DEFAULT 0 COMMENT 'Bitmask of claimed tier orders (bit order-1)',
    `updated_at`          BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`),
    KEY `idx_usv_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `doomsday_game1`.`user_batch4_pop_log` (
    `user_id`      BIGINT     NOT NULL,
    `act_type`     INT        NOT NULL COMMENT '3099=CommonWindow, 3056=CommonPopPanel, 3088=RedPacket, 1096=ExpeditionPrepare, 3059=UnchartedMonthlyAct',
    `activity_id`  BIGINT     NOT NULL DEFAULT 0,
    `show_count`   INT        NOT NULL DEFAULT 0,
    `click_count`  INT        NOT NULL DEFAULT 0,
    `last_clicked` TINYINT(1) NOT NULL DEFAULT 0,
    `last_pop_at`  BIGINT     NOT NULL DEFAULT 0,
    `updated_at`   BIGINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`, `act_type`, `activity_id`),
    KEY `idx_ub4pl_user` (`user_id`),
    KEY `idx_ub4pl_type` (`act_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Seed active 3059 UnrivaledMonthly (割草月度活动) in doomsday_activity for Server 1 (idempotent)
SET @v016_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @v016_begin_ms = (UNIX_TIMESTAMP() - 86400) * 1000;
SET @v016_end_ms   = (UNIX_TIMESTAMP() + 365 * 86400) * 1000;


DROP TEMPORARY TABLE IF EXISTS seed_activity;
CREATE TEMPORARY TABLE seed_activity LIKE doomsday_activity.activity;
DROP TEMPORARY TABLE IF EXISTS seed_activity_server;
CREATE TEMPORARY TABLE seed_activity_server LIKE doomsday_activity.activity_server;
DROP TEMPORARY TABLE IF EXISTS seed_activity_data;
CREATE TEMPORARY TABLE seed_activity_data LIKE doomsday_activity.activity_data;
INSERT INTO seed_activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time)
VALUES (9100026, 3059, '佣兵幸存者月度挑战', '迎战无尽丧尸潮与巨型Boss，赢取积分排行与专属养成奖励', @v016_begin_ms, @v016_end_ms, @v016_now_ms, 1, 18, 1, 'v016_3059.xlsx', 'v016_9100026', 0, 0, 0, 0, 0, 0, 0);

INSERT INTO seed_activity_server (id, activity_id, server_id, enable)
VALUES (9100026, 9100026, 1, 1);

INSERT INTO seed_activity_data (activity_id, xml_data, last_change_time, enable)
VALUES (9100026, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>佣兵幸存者月度挑战</zh_CN><en_US>Uncharted Monthly Challenge</en_US></item><item><id>2</id><zh_CN>每日免费参与割草月度Boss挑战，强化副官与技能冲击全服积分榜！</zh_CN><en_US>Challenge monthly bosses daily and climb the score leaderboard!</en_US></item><item><id>101</id><zh_CN>月度挑战结算奖励</zh_CN><en_US>Monthly Challenge Reward</en_US></item><item><id>102</id><zh_CN>恭喜您在佣兵幸存者月度挑战中表现优异！</zh_CN><en_US>Congratulations on your performance!</en_US></item><item><id>201</id><zh_CN>月度挑战十强荣耀</zh_CN><en_US>Top 10 Honor</en_US></item><item><id>202</id><zh_CN>恭喜跻身佣兵幸存者月度挑战前十名！</zh_CN><en_US>You placed in the Top 10!</en_US></item><item><id>301</id><zh_CN>月度挑战排行奖励</zh_CN><en_US>Rank Rewards</en_US></item><item><id>302</id><zh_CN>您的佣兵幸存者月度挑战排名奖励已送达。</zh_CN><en_US>Your rank rewards have arrived.</en_US></item></text><base_image><item><icon>icon_killmonster</icon><bg>banner_Erica</bg><banner>banner_Erica</banner><joinlevel>6</joinlevel><RankMinScore>100</RankMinScore><showHero>218103843,218103828,218103850</showHero><freeCount>3</freeCount><buyCount>5</buyCount><buyCountGold>1,50,2,100,3,150,4,200,5,300</buyCountGold><support3Price>100</support3Price><pickRange>5</pickRange><moveSpeed>5</moveSpeed><closeEnterTime>300</closeEnterTime><Jump>1</Jump><grandPrix>67240179,67240220</grandPrix></item></base_image><match_group><item><groupId>1</groupId><serverIds>1</serverIds></item></match_group><level_score_limit><item><level>1</level><max_score>50000</max_score></item><item><level>2</level><max_score>100000</max_score></item><item><level>3</level><max_score>200000</max_score></item></level_score_limit><rank_reward><item><ind>1,1</ind><reward>67240179,1,10;67240220,1,5</reward></item><item><ind>2,10</ind><reward>67240179,1,5;67240220,1,2</reward></item><item><ind>11,100</ind><reward>67240178,1,5;67240022,2,3</reward></item></rank_reward><hero><item><hero>218103843</hero><available>1</available></item><item><hero>218103828</hero><available>1</available></item><item><hero>218103810</hero><available>1</available></item><item><hero>218103847</hero><available>1</available></item></hero><pay_reward><item><recharge>0</recharge><reward>67240022,2,2;67240178,1,2</reward></item><item><recharge>100</recharge><reward>67240179,1,2;67240220,1,1</reward></item><item><recharge>500</recharge><reward>67240179,1,5;67240220,1,3</reward></item></pay_reward></root>', @v016_now_ms, 1);

-- Never attach defaults to a custom, disabled, cross-server, orphaned or wrong-type set.
DELETE s FROM seed_activity s
LEFT JOIN doomsday_activity.activity a ON a.id=s.id
LEFT JOIN doomsday_activity.activity_server m ON m.activity_id=s.id OR m.id=s.id
LEFT JOIN doomsday_activity.activity_data c ON c.activity_id=s.id
WHERE COALESCE(@aoz_seed,0)<>1 OR a.id IS NOT NULL OR m.id IS NOT NULL OR c.activity_id IS NOT NULL;

SET @expected = (SELECT COUNT(*) FROM seed_activity);
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time)
SELECT v.id, v.type, v.name, v.description, v.begin_time, v.end_time, v.last_change_time, v.visible, v.ind, v.status, v.file_name, v.random_file_name, v.preview_time, v.endview_time, v.is_notice, v.scrap, v.recommend, v.recommend_begin_time, v.recommend_end_time FROM seed_activity v;
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable)
SELECT v.id, v.activity_id, v.server_id, v.enable FROM seed_activity_server v JOIN seed_activity a ON v.activity_id=a.id;
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable)
SELECT v.activity_id, v.xml_data, v.last_change_time, v.enable FROM seed_activity_data v JOIN seed_activity a ON v.activity_id=a.id;

-- The runner checks this postcondition before committing the version.
SELECT COUNT(*) INTO @inserted FROM seed_activity s
JOIN doomsday_activity.activity a ON a.id=s.id AND a.type=s.type
JOIN doomsday_activity.activity_server m ON m.activity_id=s.id AND m.server_id=1
JOIN doomsday_activity.activity_data c ON c.activity_id=s.id;
INSERT IGNORE INTO `doomsday_game1`.`schema_migrations` (`version`, `description`)
VALUES (
    'V016',
    'AOZ 1.3.885 Batch4 Shops & RedPacket: MysteryShop (3072), CommExchange (3108), StoredValue (1059), RedPacket/CommonWindow pop logs'
);

-- An order is bound to a user, product and period when created, not when the callback arrives.
CREATE TABLE IF NOT EXISTS opening_event_order (
    order_pk BIGINT NOT NULL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    gid INT NOT NULL,
    paid_at BIGINT NULL,
    settled TINYINT GENERATED ALWAYS AS (IF(paid_at IS NULL, NULL, 1)) STORED,
    UNIQUE KEY paid_once (user_id, activity_id, settled),
    KEY by_user (user_id, activity_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS opening_event_claim (
    user_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    reward_kind VARCHAR(16) NOT NULL,
    tier INT NOT NULL,
    PRIMARY KEY (user_id, activity_id, reward_kind, tier)
) ENGINE=InnoDB;

-- Reject existing duplicates instead of choosing or deleting a player record.
SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.statistics
    WHERE table_schema=DATABASE() AND table_name='user_accl_line_data' AND index_name='uq_opening_period'),
    'DO 0', 'ALTER TABLE user_accl_line_data ADD UNIQUE KEY uq_opening_period(user_id,act_id)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Reject existing duplicates instead of choosing or deleting a player record.
SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.statistics
    WHERE table_schema=DATABASE() AND table_name='user_accl_task_act' AND index_name='uq_opening_period'),
    'DO 0', 'ALTER TABLE user_accl_task_act ADD UNIQUE KEY uq_opening_period(user_id,act_id)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- The runner rejects nulls and duplicate periods before any DDL.
SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.columns
    WHERE table_schema=DATABASE() AND table_name='user_open_fund_activity'
      AND column_name IN ('user_id','activity_id') AND is_nullable='YES'),
    'ALTER TABLE user_open_fund_activity MODIFY user_id BIGINT NOT NULL DEFAULT 0, MODIFY activity_id BIGINT NOT NULL DEFAULT 0', 'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.statistics
    WHERE table_schema=DATABASE() AND table_name='user_open_fund_activity' AND index_name='uq_opening_period'),
    'DO 0', 'ALTER TABLE user_open_fund_activity ADD UNIQUE KEY uq_opening_period(user_id,activity_id)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- The base schema uses signed TINYINT, which cannot store PaymentType 133.
SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='payment_order' AND column_name='payment_type' AND data_type='tinyint'
    AND column_type NOT LIKE '%unsigned%'), 'ALTER TABLE payment_order MODIFY payment_type SMALLINT NULL', 'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='payment_order' AND column_name='game_uuid'), 'DO 0', 'ALTER TABLE payment_order ADD game_uuid VARCHAR(64) NULL');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT IGNORE INTO schema_migrations(version,description) VALUES ('V029','Opening event order and reward fences');

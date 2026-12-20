CREATE TABLE IF NOT EXISTS opening_settlement_delivery (
    activity_type INT NOT NULL,
    period_id BIGINT NOT NULL,
    recipient_id BIGINT NOT NULL,
    reward_kind VARCHAR(32) NOT NULL,
    tier INT NOT NULL,
    PRIMARY KEY (activity_type, period_id, recipient_id, reward_kind, tier)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS opening_settlement_stage (
    activity_type INT NOT NULL,
    period_id BIGINT NOT NULL,
    stage_kind VARCHAR(32) NOT NULL,
    game_committed TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (activity_type, period_id, stage_kind)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO schema_migrations(version,description) VALUES ('V032','Opening settlement delivery and stage recovery ledger');

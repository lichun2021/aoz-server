CREATE TABLE IF NOT EXISTS doomsday_cross_kingdom_war.opening_cycle_batch_applied (
    war_id BIGINT NOT NULL,
    batch_key VARBINARY(160) NOT NULL,
    server_id INT NOT NULL,
    batch_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    unlocked_mask INT NOT NULL DEFAULT 0,
    PRIMARY KEY (war_id, batch_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO schema_migrations(version,description) VALUES ('V033','Cross-DB idempotent super cycle stage batch ledger');

CREATE TABLE IF NOT EXISTS opening_link_binding (
    task_id BIGINT NOT NULL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    start_sec INT NOT NULL,
    begin_sec INT NOT NULL,
    end_sec INT NOT NULL,
    config_xml MEDIUMTEXT NOT NULL,
    UNIQUE KEY one_task_period(user_id,activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS opening_fund_terms (
    order_pk BIGINT NOT NULL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    begin_sec INT NOT NULL,
    end_sec INT NOT NULL,
    config_xml MEDIUMTEXT NOT NULL,
    purchase_kind VARCHAR(16) NULL,
    KEY owner(user_id,activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS opening_channel_receipt (
    source_order VARBINARY(1000) NOT NULL PRIMARY KEY,
    order_pk BIGINT NOT NULL,
    source VARBINARY(45) NOT NULL,
    UNIQUE KEY one_order(order_pk)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS opening_cycle_uuid (
    war_id BIGINT NOT NULL,
    uuid_s VARBINARY(160) NOT NULL,
    uuid_t INT NOT NULL,
    PRIMARY KEY(war_id,uuid_s)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS doomsday_activity.opening_gift_debit (
    server_id INT NOT NULL,
    order_pk BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    active_time BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    refunded TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY(server_id,order_pk)
) ENGINE=InnoDB;

INSERT INTO schema_migrations(version,description) VALUES ('V031','Opening order, task and batch bindings');

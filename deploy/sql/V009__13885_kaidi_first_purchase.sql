-- AOZ 1.3.885 Official KaiDiNew (3100 最佳拍档 凯蒂3日首充)
CREATE TABLE IF NOT EXISTS user_first_purchase_kaidi (
    user_id BIGINT NOT NULL,
    buy_status INT NOT NULL DEFAULT 0,
    buy_time BIGINT NOT NULL DEFAULT 0,
    claimed_mask INT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL,
    PRIMARY KEY (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO schema_migrations (version, description)
VALUES ('V009', 'AOZ 1.3.885 Official KaiDiNew 3-Day First Purchase (最佳拍档 730200/730201)');

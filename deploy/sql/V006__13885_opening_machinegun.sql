-- V006: AOZ 1.3.885 Opening Manual Machine-Gun Defense + Tutorial/CityWar Alignment
-- Idempotent migration for doomsday_game1.

CREATE TABLE IF NOT EXISTS `user_opening_gun` (
    `user_id` BIGINT NOT NULL,
    `cleared` TINYINT NOT NULL DEFAULT 0,
    `best_score` INT NOT NULL DEFAULT 0,
    `best_kills` INT NOT NULL DEFAULT 0,
    `play_count` INT NOT NULL DEFAULT 0,
    `first_reward_claimed` TINYINT NOT NULL DEFAULT 0,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    KEY `idx_opening_gun_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Enable built-in 3D CrimsonLand / InCityWar manual heavy machine-gun wall defense
INSERT INTO `system_conf` (`server_id`, `name`, `long_value1`, `int_value1`, `string_value1`, `text_value1`)
SELECT NULL, 'is_city_war_open', 0, 1, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_conf` WHERE `name` = 'is_city_war_open');

-- Preserve operator settings and account progress on bootstrap.
INSERT IGNORE INTO `schema_migrations` (`version`, `description`)
VALUES ('V006', 'AOZ 1.3.885 Opening Manual Machine-Gun Defense + Tutorial/CityWar Lv.1 alignment');

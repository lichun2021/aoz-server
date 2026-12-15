-- V007: Align ALL accounts (including legacy tutorial_index=0) so RadarStation (16842799) & Uncharted (佣兵幸存者) work seamlessly
UPDATE user_info_ext SET tutorial_index = 1 WHERE tutorial_index != 1;
UPDATE user_mini_game SET game_type = 1 WHERE game_type != 1;

INSERT INTO schema_migrations (version, description)
VALUES ('V007', 'Fix Uncharted (佣兵幸存者) levelUnlock.xml + align all accounts tutorial_index/game_type=1')
ON DUPLICATE KEY UPDATE description = VALUES(description);

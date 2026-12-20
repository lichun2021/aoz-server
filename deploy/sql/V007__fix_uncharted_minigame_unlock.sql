-- Do not replay historical account-wide tutorial and minigame changes on bootstrap.
INSERT IGNORE INTO schema_migrations (version, description)
VALUES ('V007', 'Uncharted legacy compatibility checkpoint, preserve existing progress');

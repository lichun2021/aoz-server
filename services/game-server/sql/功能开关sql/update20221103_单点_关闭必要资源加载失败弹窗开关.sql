DELETE FROM doomsday_sso.system_config WHERE name = 'open_nosmobe';

INSERT INTO doomsday_sso.system_config (name, value) VALUES ('open_nosmobe', '0');
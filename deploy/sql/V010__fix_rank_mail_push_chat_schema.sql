-- V010: Fix missing columns causing code:202 ("世界通讯系统出现问题") in Rankings, Cross Chat, System Mail & Push Notify
-- Idempotent across doomsday_cross_kingdom_war, doomsday_activity, doomsday_cross_alli_battle, doomsday_cross_mine, and doomsday_game1.

-- CREATE fails closed if the helper name is already occupied.
DELIMITER //
CREATE PROCEDURE aoz_add_col_if_missing(
    IN p_schema VARCHAR(128),
    IN p_table  VARCHAR(128),
    IN p_col    VARCHAR(128),
    IN p_def    VARCHAR(512)
)
BEGIN
    DECLARE v_tbl_cnt INT DEFAULT 0;
    DECLARE v_col_cnt INT DEFAULT 0;
    SELECT COUNT(*) INTO v_tbl_cnt
      FROM information_schema.tables
     WHERE table_schema = p_schema AND table_name = p_table;
    IF FIND_IN_SET(CONCAT(p_schema,'.',p_table),COALESCE(@aoz_disabled,'')) = 0 THEN
        IF v_tbl_cnt = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='V010 enabled table missing or inaccessible';
        END IF;
        SELECT COUNT(*) INTO v_col_cnt
          FROM information_schema.columns
         WHERE table_schema = p_schema AND table_name = p_table AND column_name = p_col;
        IF v_col_cnt = 0 THEN
            SET @ddl = CONCAT('ALTER TABLE `', p_schema, '`.`', p_table, '` ADD COLUMN `', p_col, '` ', p_def);
            PREPARE stmt FROM @ddl;
            EXECUTE stmt;
            DEALLOCATE PREPARE stmt;
        END IF;
    END IF;
END //
DELIMITER ;

-- 1. Rankings (fixes getAllCommonRankInfoForFirstOne code:202 Unknown column 'score2' & CrossStarAlliRank)
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'cross_star_user_rank', 'score2', 'BIGINT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'cross_star_alli_rank', 'honor_building_gid', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'cross_star_alli_rank', 'honor_building_expire_time', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'cross_star_alli_rank', 'flag_icon_box', 'VARCHAR(255) NOT NULL DEFAULT ''''');

-- 2. Cross-server Battle Chat tables (topic / comment / share)
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'battle_chat_topic', 'title_effect', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'battle_chat_topic', 'emoji', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'battle_chat_topic', 'text_id', 'BIGINT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'battle_chat_topic', 'cate', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'battle_chat_comment', 'title_effect', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'battle_chat_comment', 'emoji', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'battle_chat_comment', 'text_id', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'battle_chat_share', 'give_flower', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_cross_kingdom_war', 'decorate_chris_tree_user_cross', 'last_update_time_int', 'INT NOT NULL DEFAULT 0');

-- 3. System Broadcast Mail & Push Notification (eliminates 1,100+ daily SQL error logs)
CALL aoz_add_col_if_missing('doomsday_activity', 'broadcast_mail', 'begin_time', 'BIGINT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_activity', 'broadcast_mail', 'server_id', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_activity', 'broadcast_mail', 'receiver_id', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_activity', 'broadcast_mail', 'is_popup', 'TINYINT(1) NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_activity', 'broadcast_mail', 'type', 'INT NOT NULL DEFAULT 0');

CALL aoz_add_col_if_missing('doomsday_activity', 'push_notify', 'is_send', 'TINYINT(1) NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_activity', 'push_notify', 'type', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_activity', 'push_notify', 'target_channel', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_activity', 'push_notify', 'target_country', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_activity', 'push_notify', 'sub_channel', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_activity', 'push_notify', 'regist_day', 'INT NOT NULL DEFAULT 0');

-- 4. Cross-server Army / Mine / KingdomLog columns
CALL aoz_add_col_if_missing('doomsday_cross_alli_battle', 'cross_user_army', 'titan_skin_battle_info', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_cross_alli_battle', 'cross_user_army', 'armament_battle_info', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_cross_alli_battle', 'cross_user_army', 'fighter_tech', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_cross_alli_battle', 'cross_user_army', 'fighter_battle_info', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_cross_alli_battle', 'cross_user_army', 'fighter_advance_level', 'TEXT NULL');
CALL aoz_add_col_if_missing('doomsday_cross_alli_battle', 'cross_user_army', 'fighter_skin_gid', 'VARCHAR(255) NOT NULL DEFAULT ''''');

CALL aoz_add_col_if_missing('doomsday_cross_mine', 'incity_war_global_score', 'icon', 'BIGINT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_mine', 'incity_war_global_score', 'custom_icon', 'BIGINT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_mine', 'incity_war_global_score', 'icon_box', 'INT NOT NULL DEFAULT 0');
CALL aoz_add_col_if_missing('doomsday_cross_mine', 'incity_war_global_score', 'alliance_name', 'VARCHAR(255) NOT NULL DEFAULT ''''');
CALL aoz_add_col_if_missing('doomsday_cross_mine', 'cross_mine_user_base', 'city_level', 'INT NOT NULL DEFAULT 0');

CALL aoz_add_col_if_missing('doomsday_game1', 'kingdom_log', 'king_id', 'BIGINT NOT NULL DEFAULT 0');

DROP PROCEDURE IF EXISTS aoz_add_col_if_missing;

INSERT IGNORE INTO schema_migrations (version, description)
VALUES ('V010', 'Fix missing rank/chat/mail/push/cross schema columns causing code:202 errors');

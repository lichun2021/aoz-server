-- Do not infer bindings for historical wars or player records.
CREATE TABLE IF NOT EXISTS opening_fund_receipt (
    source_order VARBINARY(1000) NOT NULL PRIMARY KEY,
    source VARCHAR(45) NOT NULL,
    order_pk BIGINT NOT NULL,
    UNIQUE KEY one_receipt(order_pk)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS opening_link_period (
    activity_id BIGINT NOT NULL PRIMARY KEY,
    begin_sec INT NOT NULL,
    end_sec INT NOT NULL,
    config_xml MEDIUMTEXT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='item_info' AND column_name IN ('user_id','gid','level') AND is_nullable='YES'),
    'ALTER TABLE item_info MODIFY user_id BIGINT NOT NULL, MODIFY gid INT NOT NULL, MODIFY level INT NOT NULL', 'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.statistics
    WHERE table_schema=DATABASE() AND table_name='item_info' AND index_name='uq_item_stack'),
    'DO 0', 'ALTER TABLE item_info ADD UNIQUE KEY uq_item_stack(user_id,gid,level)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='user_hotsale' AND column_name IN ('item_id') AND is_nullable='YES'),
    'ALTER TABLE user_hotsale MODIFY item_id INT NOT NULL DEFAULT 0', 'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.statistics
    WHERE table_schema=DATABASE() AND table_name='user_hotsale' AND index_name='uq_user_hotsale'),
    'DO 0', 'ALTER TABLE user_hotsale ADD UNIQUE KEY uq_user_hotsale(user_id,activity_id,item_id)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='doomsday_cross_kingdom_war'
    AND table_name='super_cycle_war' AND column_name='opening_activity_id'), 'DO 0',
    'ALTER TABLE doomsday_cross_kingdom_war.super_cycle_war ADD opening_activity_id BIGINT NULL');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF(EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='doomsday_cross_kingdom_war'
    AND table_name='super_cycle_war' AND column_name='opening_config'), 'DO 0',
    'ALTER TABLE doomsday_cross_kingdom_war.super_cycle_war ADD opening_config MEDIUMTEXT CHARACTER SET utf8mb4 NULL');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO schema_migrations(version,description) VALUES ('V030','Opening period snapshots, receipts and inventory');

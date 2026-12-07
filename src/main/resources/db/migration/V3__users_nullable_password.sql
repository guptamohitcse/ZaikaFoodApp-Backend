-- Safely upgrade legacy users table in MySQL 8 without failing if columns already exist
ALTER TABLE users MODIFY COLUMN password VARCHAR(255) NULL;

SET @col_status := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'status');
SET @sql_status := IF(@col_status = 0, 'ALTER TABLE users ADD COLUMN status VARCHAR(32) NOT NULL DEFAULT ''ACTIVE''', 'SELECT 1');
PREPARE stmt1 FROM @sql_status;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

SET @col_ev := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'email_verified');
SET @sql_ev := IF(@col_ev = 0, 'ALTER TABLE users ADD COLUMN email_verified TINYINT(1) NOT NULL DEFAULT 1', 'SELECT 1');
PREPARE stmt2 FROM @sql_ev;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

SET @col_2fa := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'two_factor_enabled');
SET @sql_2fa := IF(@col_2fa = 0, 'ALTER TABLE users ADD COLUMN two_factor_enabled TINYINT(1) NOT NULL DEFAULT 0', 'SELECT 1');
PREPARE stmt3 FROM @sql_2fa;
EXECUTE stmt3;
DEALLOCATE PREPARE stmt3;

SET @col_av := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'avatar_url');
SET @sql_av := IF(@col_av = 0, 'ALTER TABLE users ADD COLUMN avatar_url VARCHAR(512) NULL', 'SELECT 1');
PREPARE stmt4 FROM @sql_av;
EXECUTE stmt4;
DEALLOCATE PREPARE stmt4;

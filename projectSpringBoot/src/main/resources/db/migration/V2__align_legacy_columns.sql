-- =============================================================================
-- V2 — Align legacy DBs (created via ddl-auto=update or old dumps) to baseline.
-- Safe: ADD COLUMN only if missing (MySQL 8.0.12+ / dynamic SQL).
-- =============================================================================

-- Helper pattern: add column if not exists
-- bills.currency (Maroc MAD)
SET @db := DATABASE();

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'currency');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN currency VARCHAR(3) NULL DEFAULT ''MAD'' AFTER description',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- bills.phone may have been INT in old dumps → widen to VARCHAR(30) if integer-ish
-- (skip type change if already varchar to avoid data loss complexity)

-- users: Morocco identity fields
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'cin');
SET @sql := IF(@exist = 0,
    'ALTER TABLE users ADD COLUMN cin VARCHAR(20) NULL AFTER cell',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'amo_number');
SET @sql := IF(@exist = 0,
    'ALTER TABLE users ADD COLUMN amo_number VARCHAR(40) NULL AFTER cin',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'preferred_language');
SET @sql := IF(@exist = 0,
    'ALTER TABLE users ADD COLUMN preferred_language VARCHAR(5) NULL DEFAULT ''fr'' AFTER amo_number',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- medicines.prescription_id (Prescription @OneToMany JoinColumn)
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'medicines' AND COLUMN_NAME = 'prescription_id');
SET @sql := IF(@exist = 0,
    'ALTER TABLE medicines ADD COLUMN prescription_id BIGINT NULL',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- tests.test_id (Prescription TestEntityList JoinColumn)
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'test_id');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN test_id BIGINT NULL',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- audit_logs table if completely missing on very old installs
CREATE TABLE IF NOT EXISTS audit_logs (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(150) NULL,
    action      VARCHAR(80)  NOT NULL,
    resource    VARCHAR(255) NULL,
    ip_address  VARCHAR(64)  NULL,
    details     VARCHAR(500) NULL,
    success     BIT(1)       NOT NULL DEFAULT b'0',
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_audit_created_at (created_at),
    KEY idx_audit_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Useful indexes if missing
SET @exist := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'appointments' AND INDEX_NAME = 'idx_appointments_date');
SET @sql := IF(@exist = 0,
    'CREATE INDEX idx_appointments_date ON appointments (date)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND INDEX_NAME = 'idx_users_role');
SET @sql := IF(@exist = 0,
    'CREATE INDEX idx_users_role ON users (role)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

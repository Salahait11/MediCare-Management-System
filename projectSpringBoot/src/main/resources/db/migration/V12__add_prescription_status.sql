-- =============================================================================
-- V12 — Add missing status column to prescriptions table
-- =============================================================================

SET NAMES utf8mb4;

SET @db := DATABASE();

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'prescriptions' AND COLUMN_NAME = 'status');
SET @sql := IF(@exist = 0,
    'ALTER TABLE prescriptions ADD COLUMN status VARCHAR(30) NULL AFTER notes',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

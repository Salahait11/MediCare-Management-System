-- =============================================================================
-- V13 — Align tests table with TestEntity JPA entity
--
-- TestEntity now includes:
--   • status          (LabStatus enum: PENDING | COLLECTED | IN_PROGRESS | COMPLETED | VALIDATED | CANCELLED)
--   • priority        (LabPriority enum: NORMAL | URGENT | STAT)
--   • patient_id      FK → users
--   • doctor_id       FK → users
--   • lab_technician_id FK → users
--   • collected_at, started_at, completed_at, validated_at (workflow timestamps)
--
-- The old column test_id (FK → prescriptions) is kept for backward compatibility
-- with the reports FK (reports.test_id → tests.id) — do NOT drop it here.
-- =============================================================================

-- ---- Add status column (lab workflow state machine) -------------------------
ALTER TABLE tests
    ADD COLUMN IF NOT EXISTS status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    ADD COLUMN IF NOT EXISTS priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL';

-- ---- Add user FK columns (patient / requesting doctor / lab technician) -----
ALTER TABLE tests
    ADD COLUMN IF NOT EXISTS patient_id       BIGINT NULL,
    ADD COLUMN IF NOT EXISTS doctor_id        BIGINT NULL,
    ADD COLUMN IF NOT EXISTS lab_technician_id BIGINT NULL;

-- ---- Add workflow timestamps ------------------------------------------------
ALTER TABLE tests
    ADD COLUMN IF NOT EXISTS collected_at  DATETIME(6) NULL,
    ADD COLUMN IF NOT EXISTS started_at    DATETIME(6) NULL,
    ADD COLUMN IF NOT EXISTS completed_at  DATETIME(6) NULL,
    ADD COLUMN IF NOT EXISTS validated_at  DATETIME(6) NULL;

-- ---- Indexes (match @Index on TestEntity) -----------------------------------
-- idx_tests_tenant already exists from V8
-- idx_tests_patient
SET @exist := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME   = 'tests'
      AND INDEX_NAME   = 'idx_tests_patient'
);
SET @sql := IF(@exist = 0,
    'CREATE INDEX idx_tests_patient ON tests (patient_id)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- idx_tests_doctor
SET @exist := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME   = 'tests'
      AND INDEX_NAME   = 'idx_tests_doctor'
);
SET @sql := IF(@exist = 0,
    'CREATE INDEX idx_tests_doctor ON tests (doctor_id)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- idx_tests_status
SET @exist := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME   = 'tests'
      AND INDEX_NAME   = 'idx_tests_status'
);
SET @sql := IF(@exist = 0,
    'CREATE INDEX idx_tests_status ON tests (status)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- idx_tests_priority
SET @exist := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME   = 'tests'
      AND INDEX_NAME   = 'idx_tests_priority'
);
SET @sql := IF(@exist = 0,
    'CREATE INDEX idx_tests_priority ON tests (priority)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---- Foreign key constraints (conditional to survive re-run) ----------------

-- fk_tests_patient
SET @exist := (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND TABLE_NAME        = 'tests'
      AND CONSTRAINT_NAME   = 'fk_tests_patient'
);
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD CONSTRAINT fk_tests_patient FOREIGN KEY (patient_id) REFERENCES users (id) ON DELETE SET NULL',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- fk_tests_doctor
SET @exist := (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND TABLE_NAME        = 'tests'
      AND CONSTRAINT_NAME   = 'fk_tests_doctor'
);
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD CONSTRAINT fk_tests_doctor FOREIGN KEY (doctor_id) REFERENCES users (id) ON DELETE SET NULL',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- fk_tests_lab_technician
SET @exist := (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND TABLE_NAME        = 'tests'
      AND CONSTRAINT_NAME   = 'fk_tests_lab_technician'
);
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD CONSTRAINT fk_tests_lab_technician FOREIGN KEY (lab_technician_id) REFERENCES users (id) ON DELETE SET NULL',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- =============================================================================
-- V6 — Split User "god-table" into role-specific profiles
-- doctor_*/nurse_* sparse columns + patient cin/amo → dedicated 1:1 tables.
-- API DTOs keep flat fields; service/mapper hydrate from profiles.
-- =============================================================================

-- ---------------------------------------------------------------------------
-- Doctor profile (degree, speciality, license)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS doctor_profiles (
    user_id     BIGINT       NOT NULL,
    degree      VARCHAR(255) NULL,
    speciality  VARCHAR(255) NULL,
    license     VARCHAR(255) NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT fk_doctor_profiles_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Nurse profile
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS nurse_profiles (
    user_id     BIGINT       NOT NULL,
    degree      VARCHAR(255) NULL,
    speciality  VARCHAR(255) NULL,
    license     VARCHAR(255) NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT fk_nurse_profiles_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Patient profile (CIN, AMO/CNSS coverage)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS patient_profiles (
    user_id     BIGINT       NOT NULL,
    cin         VARCHAR(20)  NULL,
    amo_number  VARCHAR(40)  NULL,
    PRIMARY KEY (user_id),
    KEY idx_patient_profiles_cin (cin),
    CONSTRAINT fk_patient_profiles_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Migrate existing sparse columns into profile tables (idempotent INSERT)
-- ---------------------------------------------------------------------------
INSERT INTO doctor_profiles (user_id, degree, speciality, license)
SELECT u.id, u.doctor_degree, u.doctor_speciality, u.doctor_license
FROM users u
WHERE (u.role = 'DOCTOR'
       OR u.doctor_degree IS NOT NULL
       OR u.doctor_speciality IS NOT NULL
       OR u.doctor_license IS NOT NULL)
  AND NOT EXISTS (SELECT 1 FROM doctor_profiles d WHERE d.user_id = u.id);

INSERT INTO nurse_profiles (user_id, degree, speciality, license)
SELECT u.id, u.nurse_degree, u.nurse_speciality, u.nurse_license
FROM users u
WHERE (u.role = 'NURSE'
       OR u.nurse_degree IS NOT NULL
       OR u.nurse_speciality IS NOT NULL
       OR u.nurse_license IS NOT NULL)
  AND NOT EXISTS (SELECT 1 FROM nurse_profiles n WHERE n.user_id = u.id);

INSERT INTO patient_profiles (user_id, cin, amo_number)
SELECT u.id, u.cin, u.amo_number
FROM users u
WHERE (u.role = 'PATIENT'
       OR u.cin IS NOT NULL
       OR u.amo_number IS NOT NULL)
  AND NOT EXISTS (SELECT 1 FROM patient_profiles p WHERE p.user_id = u.id);

-- ---------------------------------------------------------------------------
-- Drop god-table columns from users (idempotent)
-- ---------------------------------------------------------------------------
SET @db := DATABASE();

-- Drop index on cin before dropping column (name may vary)
SET @exist := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE table_schema = @db AND table_name = 'users' AND index_name = 'idx_users_cin');
SET @sql := IF(@exist > 0, 'DROP INDEX idx_users_cin ON users', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'doctor_degree');
SET @sql := IF(@exist > 0, 'ALTER TABLE users DROP COLUMN doctor_degree', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'doctor_speciality');
SET @sql := IF(@exist > 0, 'ALTER TABLE users DROP COLUMN doctor_speciality', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'doctor_license');
SET @sql := IF(@exist > 0, 'ALTER TABLE users DROP COLUMN doctor_license', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'nurse_degree');
SET @sql := IF(@exist > 0, 'ALTER TABLE users DROP COLUMN nurse_degree', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'nurse_speciality');
SET @sql := IF(@exist > 0, 'ALTER TABLE users DROP COLUMN nurse_speciality', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'nurse_license');
SET @sql := IF(@exist > 0, 'ALTER TABLE users DROP COLUMN nurse_license', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'cin');
SET @sql := IF(@exist > 0, 'ALTER TABLE users DROP COLUMN cin', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND COLUMN_NAME = 'amo_number');
SET @sql := IF(@exist > 0, 'ALTER TABLE users DROP COLUMN amo_number', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

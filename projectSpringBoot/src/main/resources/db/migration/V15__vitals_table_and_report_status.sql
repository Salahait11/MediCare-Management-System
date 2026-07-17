-- V15 — Add vitals table and reports.status column

CREATE TABLE IF NOT EXISTS vitals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL DEFAULT 'main',
    patient_id BIGINT NOT NULL,
    recorded_by_id BIGINT,
    systolic DOUBLE,
    diastolic DOUBLE,
    temperature DOUBLE,
    weight DOUBLE,
    heart_rate DOUBLE,
    oxygen_saturation DOUBLE,
    respiratory_rate DOUBLE,
    notes VARCHAR(500),
    recorded_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    INDEX idx_vitals_tenant (tenant_id),
    INDEX idx_vitals_patient (patient_id),
    INDEX idx_vitals_recorded_by (recorded_by_id),
    INDEX idx_vitals_recorded_at (recorded_at),
    CONSTRAINT fk_vitals_patient FOREIGN KEY (patient_id) REFERENCES users(id),
    CONSTRAINT fk_vitals_recorded_by FOREIGN KEY (recorded_by_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET @dbname = DATABASE();
SET @columnname = 'status';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
   AND TABLE_NAME = 'reports'
   AND COLUMN_NAME = @columnname
  ) > 0,
  'SELECT 1',
  'ALTER TABLE reports ADD COLUMN status VARCHAR(30)'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- =============================================================================
-- V10 — Tables manquantes : bill_payments, medicine_lots, notifications
-- Ces tables existent dans les entités JPA mais n'avaient pas été créées par
-- les migrations précédentes.
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------------
-- bill_payments (BillPayment entity)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bill_payments (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    bill_id         BIGINT       NOT NULL,
    amount          INT          NOT NULL,
    payment_method  VARCHAR(30)  NULL     DEFAULT 'CASH',
    reference       VARCHAR(100) NULL,
    payment_date    DATETIME(6)  NOT NULL,
    recorded_by     VARCHAR(50)  NULL,
    notes           VARCHAR(500) NULL,
    payment_status  VARCHAR(20)  NULL     DEFAULT 'CONFIRMED',
    tenant_id       VARCHAR(64)  NOT NULL DEFAULT 'main',
    PRIMARY KEY (id),
    KEY idx_payment_bill (bill_id),
    KEY idx_payment_tenant (tenant_id),
    KEY idx_payment_date (payment_date),
    CONSTRAINT fk_payment_bill
        FOREIGN KEY (bill_id) REFERENCES bills (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- medicine_lots (MedicineLot entity)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS medicine_lots (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    medicine_id        BIGINT       NOT NULL,
    lot_number         VARCHAR(50)  NOT NULL,
    expiry_date        DATE         NOT NULL,
    quantity_received  INT          NOT NULL,
    quantity_remaining INT          NOT NULL,
    purchase_price     INT          NULL,
    selling_price      INT          NULL,
    supplier_name      VARCHAR(100) NULL,
    supplier_ref       VARCHAR(100) NULL,
    received_date      DATE         NOT NULL,
    notes              VARCHAR(500) NULL,
    created_at         DATETIME(6)  NULL,
    updated_at         DATETIME(6)  NULL,
    tenant_id          VARCHAR(64)  NOT NULL DEFAULT 'main',
    PRIMARY KEY (id),
    KEY idx_lot_tenant (tenant_id),
    KEY idx_lot_medicine (medicine_id),
    KEY idx_lot_number (lot_number),
    KEY idx_lot_expiry (expiry_date),
    KEY idx_lot_supplier (supplier_name),
    CONSTRAINT fk_lot_medicine
        FOREIGN KEY (medicine_id) REFERENCES medicines (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- notifications (Notification entity)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_id      BIGINT       NULL,
    target_role  VARCHAR(30)  NULL,
    type         VARCHAR(50)  NOT NULL,
    priority     VARCHAR(20)  NULL     DEFAULT 'INFO',
    title        VARCHAR(200) NOT NULL,
    message      VARCHAR(1000) NULL,
    payload      JSON         NULL,
    action_url   VARCHAR(500) NULL,
    is_read      BIT(1)       NOT NULL DEFAULT b'0',
    read_at      DATETIME(6)  NULL,
    created_at   DATETIME(6)  NOT NULL,
    tenant_id    VARCHAR(64)  NOT NULL DEFAULT 'main',
    PRIMARY KEY (id),
    KEY idx_notif_tenant (tenant_id),
    KEY idx_notif_user (user_id),
    KEY idx_notif_role (target_role),
    KEY idx_notif_read (is_read),
    KEY idx_notif_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------------
-- Add missing columns on medicines (from JPA entity)
-- ---------------------------------------------------------------------------
SET @db := DATABASE();

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'medicines' AND COLUMN_NAME = 'lot_number');
SET @sql := IF(@exist = 0,
    'ALTER TABLE medicines ADD COLUMN lot_number VARCHAR(50) NULL AFTER stock',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'medicines' AND COLUMN_NAME = 'expiry_date');
SET @sql := IF(@exist = 0,
    'ALTER TABLE medicines ADD COLUMN expiry_date DATE NULL AFTER lot_number',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'medicines' AND COLUMN_NAME = 'supplier_name');
SET @sql := IF(@exist = 0,
    'ALTER TABLE medicines ADD COLUMN supplier_name VARCHAR(100) NULL AFTER expiry_date',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'medicines' AND COLUMN_NAME = 'supplier_ref');
SET @sql := IF(@exist = 0,
    'ALTER TABLE medicines ADD COLUMN supplier_ref VARCHAR(100) NULL AFTER supplier_name',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'medicines' AND COLUMN_NAME = 'purchase_price');
SET @sql := IF(@exist = 0,
    'ALTER TABLE medicines ADD COLUMN purchase_price INT NOT NULL DEFAULT 0 AFTER supplier_ref',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'medicines' AND COLUMN_NAME = 'min_stock_threshold');
SET @sql := IF(@exist = 0,
    'ALTER TABLE medicines ADD COLUMN min_stock_threshold INT NOT NULL DEFAULT 10 AFTER purchase_price',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------------------
-- Add missing columns on appointments (from JPA entity)
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'appointments' AND COLUMN_NAME = 'priority');
SET @sql := IF(@exist = 0,
    'ALTER TABLE appointments ADD COLUMN priority VARCHAR(20) NULL DEFAULT ''NORMAL'' AFTER status',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'appointments' AND COLUMN_NAME = 'arrived_at');
SET @sql := IF(@exist = 0,
    'ALTER TABLE appointments ADD COLUMN arrived_at DATETIME(6) NULL AFTER priority',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'appointments' AND COLUMN_NAME = 'consultation_started_at');
SET @sql := IF(@exist = 0,
    'ALTER TABLE appointments ADD COLUMN consultation_started_at DATETIME(6) NULL AFTER arrived_at',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'appointments' AND COLUMN_NAME = 'no_show_at');
SET @sql := IF(@exist = 0,
    'ALTER TABLE appointments ADD COLUMN no_show_at DATETIME(6) NULL AFTER consultation_started_at',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'appointments' AND COLUMN_NAME = 'cancellation_reason');
SET @sql := IF(@exist = 0,
    'ALTER TABLE appointments ADD COLUMN cancellation_reason VARCHAR(500) NULL AFTER no_show_at',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'appointments' AND COLUMN_NAME = 'cancelled_by');
SET @sql := IF(@exist = 0,
    'ALTER TABLE appointments ADD COLUMN cancelled_by VARCHAR(20) NULL AFTER cancellation_reason',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------------------
-- Add missing columns on tests (from JPA entity: status, priority, lab_technician, timestamps)
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'status');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN status VARCHAR(30) NULL DEFAULT ''PENDING''',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'priority');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN priority VARCHAR(20) NULL DEFAULT ''NORMAL'' AFTER status',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'patient_id');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN patient_id BIGINT NULL AFTER priority',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'doctor_id');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN doctor_id BIGINT NULL AFTER patient_id',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'lab_technician_id');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN lab_technician_id BIGINT NULL AFTER doctor_id',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'collected_at');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN collected_at DATETIME(6) NULL AFTER lab_technician_id',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'started_at');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN started_at DATETIME(6) NULL AFTER collected_at',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'completed_at');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN completed_at DATETIME(6) NULL AFTER started_at',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'tests' AND COLUMN_NAME = 'validated_at');
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD COLUMN validated_at DATETIME(6) NULL AFTER completed_at',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

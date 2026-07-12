-- =============================================================================
-- V1 — Baseline schema Clinique Atlas Santé (HMS)
-- Matches JPA entities + SpringPhysicalNamingStrategy (camelCase → snake_case)
-- Fresh installs: Flyway creates all tables.
-- Existing DBs without flyway_schema_history: use baseline-on-migrate (see config).
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------------
-- departments
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS departments (
    id              INT          NOT NULL AUTO_INCREMENT,
    department_name VARCHAR(255) NULL,
    description     VARCHAR(255) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- users (all roles)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    name                VARCHAR(255) NULL,
    email               VARCHAR(255) NULL,
    password            VARCHAR(255) NULL,
    cell                VARCHAR(30)  NULL,
    cin                 VARCHAR(20)  NULL,
    amo_number          VARCHAR(40)  NULL,
    preferred_language  VARCHAR(5)   NULL,
    age                 INT          NOT NULL DEFAULT 0,
    gender              VARCHAR(255) NULL,
    birthday            DATETIME(6)  NULL,
    address             VARCHAR(255) NULL,
    image               VARCHAR(255) NULL,
    doctor_degree       VARCHAR(255) NULL,
    doctor_speciality   VARCHAR(255) NULL,
    doctor_license      VARCHAR(255) NULL,
    nurse_degree        VARCHAR(255) NULL,
    nurse_speciality    VARCHAR(255) NULL,
    nurse_license       VARCHAR(255) NULL,
    department_id       INT          NULL,
    role                VARCHAR(50)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    KEY idx_users_department (department_id),
    KEY idx_users_role (role),
    CONSTRAINT fk_users_department
        FOREIGN KEY (department_id) REFERENCES departments (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- audit_logs
-- ---------------------------------------------------------------------------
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

-- ---------------------------------------------------------------------------
-- manufacturers
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS manufacturers (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    manufacturer_name  VARCHAR(255) NULL,
    address            VARCHAR(255) NULL,
    contact_number     VARCHAR(255) NULL,
    email              VARCHAR(255) NULL,
    created_at         DATETIME(6)  NULL,
    updated_at         DATETIME(6)  NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- medicines
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS medicines (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    medicine_name      VARCHAR(255) NULL,
    dosage_form        VARCHAR(255) NULL,
    instructions       VARCHAR(255) NULL,
    medicine_strength  VARCHAR(255) NULL,
    price              INT          NOT NULL DEFAULT 0,
    stock              INT          NOT NULL DEFAULT 0,
    created_at         DATETIME(6)  NULL,
    updated_at         DATETIME(6)  NULL,
    manufacturer_id    BIGINT       NULL,
    prescription_id    BIGINT       NULL,
    PRIMARY KEY (id),
    KEY idx_medicines_manufacturer (manufacturer_id),
    KEY idx_medicines_prescription (prescription_id),
    CONSTRAINT fk_medicines_manufacturer
        FOREIGN KEY (manufacturer_id) REFERENCES manufacturers (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- tests (lab)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tests (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    test_name     VARCHAR(255) NULL,
    description   VARCHAR(255) NULL,
    result        VARCHAR(255) NULL,
    instructions  VARCHAR(255) NULL,
    created_at    DATETIME(6)  NULL,
    updated_at    DATETIME(6)  NULL,
    test_id       BIGINT       NULL,
    PRIMARY KEY (id),
    KEY idx_tests_prescription_ref (test_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- prescriptions
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS prescriptions (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    prescription_date  DATETIME(6)  NULL,
    notes              VARCHAR(255) NULL,
    created_at         DATETIME(6)  NULL,
    updated_at         DATETIME(6)  NULL,
    doctor_id          BIGINT       NULL,
    patient_id         BIGINT       NULL,
    PRIMARY KEY (id),
    KEY idx_prescriptions_doctor (doctor_id),
    KEY idx_prescriptions_patient (patient_id),
    CONSTRAINT fk_prescriptions_doctor
        FOREIGN KEY (doctor_id) REFERENCES users (id),
    CONSTRAINT fk_prescriptions_patient
        FOREIGN KEY (patient_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- FK from medicines / tests to prescriptions (added after prescriptions exists)
-- Safe re-run: ignore if already present via procedure-free checks (MySQL 8.0.29+)
SET @exist := (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND TABLE_NAME = 'medicines'
      AND CONSTRAINT_NAME = 'fk_medicines_prescription'
);
SET @sql := IF(@exist = 0,
    'ALTER TABLE medicines ADD CONSTRAINT fk_medicines_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions (id)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND TABLE_NAME = 'tests'
      AND CONSTRAINT_NAME = 'fk_tests_prescription'
);
SET @sql := IF(@exist = 0,
    'ALTER TABLE tests ADD CONSTRAINT fk_tests_prescription FOREIGN KEY (test_id) REFERENCES prescriptions (id)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------------------
-- appointments
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS appointments (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(255) NULL,
    email      VARCHAR(255) NULL,
    phone      VARCHAR(255) NULL,
    gender     VARCHAR(255) NULL,
    age        VARCHAR(255) NULL,
    birthday   DATE         NULL,
    date       DATE         NULL,
    time       TIME(6)      NULL,
    notes      VARCHAR(255) NULL,
    user_id    BIGINT       NULL,
    doctor_id  BIGINT       NULL,
    PRIMARY KEY (id),
    KEY idx_appointments_user (user_id),
    KEY idx_appointments_doctor (doctor_id),
    KEY idx_appointments_date (date),
    CONSTRAINT fk_appointments_user
        FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_appointments_doctor
        FOREIGN KEY (doctor_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- bills
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bills (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(255) NULL,
    phone           VARCHAR(30)  NULL,
    email           VARCHAR(255) NULL,
    address         VARCHAR(255) NULL,
    invoice_date    DATE         NULL,
    total_amount    INT          NOT NULL DEFAULT 0,
    amount_paid     INT          NOT NULL DEFAULT 0,
    balance         INT          NOT NULL DEFAULT 0,
    status          VARCHAR(255) NULL,
    description     VARCHAR(255) NULL,
    currency        VARCHAR(3)   NULL DEFAULT 'MAD',
    created_at      DATETIME(6)  NULL,
    updated_at      DATETIME(6)  NULL,
    patient_id      BIGINT       NULL,
    doctor_id       BIGINT       NULL,
    pharmacist_id   BIGINT       NULL,
    PRIMARY KEY (id),
    KEY idx_bills_patient (patient_id),
    KEY idx_bills_doctor (doctor_id),
    KEY idx_bills_pharmacist (pharmacist_id),
    CONSTRAINT fk_bills_patient
        FOREIGN KEY (patient_id) REFERENCES users (id),
    CONSTRAINT fk_bills_doctor
        FOREIGN KEY (doctor_id) REFERENCES users (id),
    CONSTRAINT fk_bills_pharmacist
        FOREIGN KEY (pharmacist_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- bills_medicine_list (Bill @ManyToMany medicineList)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bills_medicine_list (
    bill_id          BIGINT NOT NULL,
    medicine_list_id BIGINT NOT NULL,
    KEY idx_bml_medicine (medicine_list_id),
    KEY idx_bml_bill (bill_id),
    CONSTRAINT fk_bml_medicine
        FOREIGN KEY (medicine_list_id) REFERENCES medicines (id),
    CONSTRAINT fk_bml_bill
        FOREIGN KEY (bill_id) REFERENCES bills (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- reports
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reports (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    report_name     VARCHAR(255) NULL,
    description     VARCHAR(255) NULL,
    sample_id       VARCHAR(255) NULL,
    report_result   VARCHAR(255) NULL,
    interpretation  VARCHAR(255) NULL,
    patient_id      BIGINT       NULL,
    test_id         BIGINT       NULL,
    test_date       DATETIME(6)  NULL,
    created_at      DATETIME(6)  NULL,
    updated_at      DATETIME(6)  NULL,
    PRIMARY KEY (id),
    KEY idx_reports_patient (patient_id),
    KEY idx_reports_test (test_id),
    CONSTRAINT fk_reports_patient
        FOREIGN KEY (patient_id) REFERENCES users (id),
    CONSTRAINT fk_reports_test
        FOREIGN KEY (test_id) REFERENCES tests (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- diagnostics
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS diagnostics (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    test_date    DATETIME(6)  NULL,
    test_result  VARCHAR(255) NULL,
    price        INT          NOT NULL DEFAULT 0,
    created_at   DATETIME(6)  NULL,
    updated_at   DATETIME(6)  NULL,
    doctor_id    BIGINT       NOT NULL,
    patient_id   BIGINT       NOT NULL,
    PRIMARY KEY (id),
    KEY idx_diagnostics_doctor (doctor_id),
    KEY idx_diagnostics_patient (patient_id),
    CONSTRAINT fk_diagnostics_doctor
        FOREIGN KEY (doctor_id) REFERENCES users (id),
    CONSTRAINT fk_diagnostics_patient
        FOREIGN KEY (patient_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;

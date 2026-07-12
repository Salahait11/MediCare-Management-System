-- =============================================================================
-- V4 — Indexes FK / filtres métier (perf P1)
-- Idempotent: safe on DBs that already have some indexes from V1 baseline.
-- Covers filters used by repositories + dashboard GROUP BY date ranges.
-- =============================================================================

-- ---------------------------------------------------------------------------
-- Helper pattern: create index only if missing (MySQL 8)
-- ---------------------------------------------------------------------------

-- users: login + role filters already in V1 (uk_users_email, idx_users_role, idx_users_department)
-- Extra: CIN lookup (Morocco identity)
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'users' AND index_name = 'idx_users_cin');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_users_cin ON users (cin)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- departments: name search
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'departments' AND index_name = 'idx_departments_name');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_departments_name ON departments (department_name)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- manufacturers: name
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'manufacturers' AND index_name = 'idx_manufacturers_name');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_manufacturers_name ON manufacturers (manufacturer_name)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------------------------------------------------------------------------
-- appointments
-- V1 has: user_id, doctor_id, date
-- Missing: email (patient access / public RDV), composites for charts
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'appointments' AND index_name = 'idx_appointments_email');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_appointments_email ON appointments (email)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'appointments' AND index_name = 'idx_appointments_doctor_date');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_appointments_doctor_date ON appointments (doctor_id, date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'appointments' AND index_name = 'idx_appointments_user_date');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_appointments_user_date ON appointments (user_id, date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'appointments' AND index_name = 'idx_appointments_name');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_appointments_name ON appointments (name)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- Ensure FK indexes exist even on legacy ddl-auto DBs
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'appointments' AND index_name = 'idx_appointments_user');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_appointments_user ON appointments (user_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'appointments' AND index_name = 'idx_appointments_doctor');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_appointments_doctor ON appointments (doctor_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'appointments' AND index_name = 'idx_appointments_date');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_appointments_date ON appointments (date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------------------------------------------------------------------------
-- bills
-- V1 has patient/doctor/pharmacist FKs
-- Missing: status, invoice_date, created_at, composites for dashboard
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'bills' AND index_name = 'idx_bills_status');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_bills_status ON bills (status)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'bills' AND index_name = 'idx_bills_invoice_date');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_bills_invoice_date ON bills (invoice_date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'bills' AND index_name = 'idx_bills_created_at');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_bills_created_at ON bills (created_at)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'bills' AND index_name = 'idx_bills_patient_invoice');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_bills_patient_invoice ON bills (patient_id, invoice_date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'bills' AND index_name = 'idx_bills_pharmacist_invoice');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_bills_pharmacist_invoice ON bills (pharmacist_id, invoice_date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'bills' AND index_name = 'idx_bills_patient');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_bills_patient ON bills (patient_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'bills' AND index_name = 'idx_bills_doctor');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_bills_doctor ON bills (doctor_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'bills' AND index_name = 'idx_bills_pharmacist');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_bills_pharmacist ON bills (pharmacist_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------------------------------------------------------------------------
-- medicines
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'medicines' AND index_name = 'idx_medicines_stock');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_medicines_stock ON medicines (stock)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'medicines' AND index_name = 'idx_medicines_name');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_medicines_name ON medicines (medicine_name)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'medicines' AND index_name = 'idx_medicines_manufacturer');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_medicines_manufacturer ON medicines (manufacturer_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------------------------------------------------------------------------
-- prescriptions
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'prescriptions' AND index_name = 'idx_prescriptions_date');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_prescriptions_date ON prescriptions (prescription_date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'prescriptions' AND index_name = 'idx_prescriptions_doctor_date');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_prescriptions_doctor_date ON prescriptions (doctor_id, prescription_date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'prescriptions' AND index_name = 'idx_prescriptions_patient_date');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_prescriptions_patient_date ON prescriptions (patient_id, prescription_date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'prescriptions' AND index_name = 'idx_prescriptions_doctor');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_prescriptions_doctor ON prescriptions (doctor_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'prescriptions' AND index_name = 'idx_prescriptions_patient');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_prescriptions_patient ON prescriptions (patient_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------------------------------------------------------------------------
-- reports / diagnostics / tests
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'reports' AND index_name = 'idx_reports_test_date');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_reports_test_date ON reports (test_date)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'reports' AND index_name = 'idx_reports_patient');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_reports_patient ON reports (patient_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'reports' AND index_name = 'idx_reports_test');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_reports_test ON reports (test_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'diagnostics' AND index_name = 'idx_diagnostics_doctor');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_diagnostics_doctor ON diagnostics (doctor_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'diagnostics' AND index_name = 'idx_diagnostics_patient');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_diagnostics_patient ON diagnostics (patient_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'tests' AND index_name = 'idx_tests_name');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_tests_name ON tests (test_name)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------------------------------------------------------------------------
-- refresh_tokens: active sessions per user
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens' AND index_name = 'idx_refresh_tokens_user_revoked');
SET @sql := IF(@exist = 0,
    'CREATE INDEX idx_refresh_tokens_user_revoked ON refresh_tokens (user_id, revoked_at)',
    'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ---------------------------------------------------------------------------
-- audit_logs: action filter (admin audit UI)
-- ---------------------------------------------------------------------------
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'audit_logs' AND index_name = 'idx_audit_action');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_audit_action ON audit_logs (action)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- users role + department composite (staff by department counts)
SET @exist := (SELECT COUNT(1) FROM information_schema.statistics
               WHERE table_schema = DATABASE() AND table_name = 'users' AND index_name = 'idx_users_role_department');
SET @sql := IF(@exist = 0, 'CREATE INDEX idx_users_role_department ON users (role, department_id)', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

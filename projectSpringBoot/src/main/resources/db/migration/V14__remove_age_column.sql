-- =============================================================================
-- V14 — Remove age column from appointments and users tables
-- =============================================================================

ALTER TABLE appointments DROP COLUMN age;
ALTER TABLE users DROP COLUMN age;

-- V17: Add encounter_id column to bills table for auto-generated consultation invoices
-- This column links a bill to the encounter that generated it, enabling robust deduplication.

ALTER TABLE bills
    ADD COLUMN encounter_id BIGINT NULL COMMENT 'FK to encounters.id — set for auto-generated consultation invoices';

CREATE INDEX idx_bills_encounter ON bills (encounter_id);

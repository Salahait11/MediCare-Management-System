-- =============================================================================
-- V7 — Add staff MFA/TOTP support
-- Stores a per-user TOTP secret and an enable flag.
-- =============================================================================

ALTER TABLE users
    ADD COLUMN mfa_enabled TINYINT(1) NOT NULL DEFAULT 0 AFTER password,
    ADD COLUMN mfa_secret VARCHAR(128) NULL AFTER mfa_enabled;
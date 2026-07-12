-- =============================================================================
-- V3 — Server-side refresh token store (revocation + rotation)
-- Tokens are stored as SHA-256 hashes only (never store raw JWT).
-- =============================================================================

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    token_hash         VARCHAR(64)  NOT NULL,
    user_id            BIGINT       NOT NULL,
    expires_at         DATETIME(6)  NOT NULL,
    revoked_at         DATETIME(6)  NULL,
    replaced_by_hash   VARCHAR(64)  NULL,
    created_at         DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_token_hash (token_hash),
    KEY idx_refresh_tokens_user (user_id),
    KEY idx_refresh_tokens_expires (expires_at),
    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
